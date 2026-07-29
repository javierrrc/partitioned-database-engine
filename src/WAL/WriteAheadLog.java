package WAL;
import java.io.File;
import java.io.FileWriter;
import java.io.FileReader;
import java.io.IOException;
import java.util.List;
import java.util.NoSuchElementException;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.stream.Collectors;

import WAL.LogEntry.Type;
import apply.PartitionRecord;
import apply.PartitionStore;
import apply.PartitionRecord.AccessEvent.AccessType;

/**
 * Class to write PUT and DELETE entries to a write ahead log file.
 * 
 * @version 1.0
 */
public class WriteAheadLog {
    private final File logFile;
    private final BufferedWriter writer;
    private final BufferedReader reader;

    /**
     * Constructor for WAL that takes in file path as parameter
     * @param logFile file path to log
     * @throws IOException if file unavailable
     */
    public WriteAheadLog(File logFile) throws IOException {
        this.logFile = logFile;
        this.writer = new BufferedWriter(new FileWriter(logFile, true));
        this.reader = new BufferedReader(new FileReader(logFile));
    }

    /**
     * Write a PUT entry to the log file
     * @param record record that was put
     * @throws IOException if file unavailable
     */
    public void writePut(PartitionRecord record) throws IOException {
        if (record instanceof PartitionRecord.AccessEvent e) {
            writer.write("PUT");
            writer.newLine();
            writer.write(e.partition());
            writer.newLine();
            writer.write(String.valueOf(e.timestamp()));
            writer.newLine();
            writer.write("ACCESS");
            writer.newLine();
            writer.write(e.type().toString()); // ENTRANCE or EXIT
            writer.newLine();
            writer.write(String.join("|", e.actorIds()));
            writer.newLine();
            writer.write(String.valueOf(e.numExcluded()));
            writer.newLine();
            writer.write("---END---");
            writer.newLine();
        } else if (record instanceof PartitionRecord.ReadingBatch b) {
            writer.write("PUT");
            writer.newLine();
            writer.write(b.partition());
            writer.newLine();
            writer.write(String.valueOf(b.timestamp()));
            writer.newLine();
            writer.write("READING");
            writer.newLine();
            writer.write(b.sourceId());
            writer.newLine();
            writer.write(b.readings().stream()
                .map(String::valueOf)
                .collect(java.util.stream.Collectors.joining("|")));
            writer.newLine();
            writer.write("---END---");
            writer.newLine();
        }
        writer.flush();
    }

    /**
     * Write a DELETE entry to the log file
     * @param partition partition to delete from
     * @param timestamp timestamp that was deleted
     * @throws IOException if file unavailable
     */
    public void writeDelete(String partition, long timestamp) throws IOException {
        writer.write("DELETE");
        writer.newLine();
        writer.write(partition);
        writer.newLine();
        writer.write(String.valueOf(timestamp));
        writer.newLine();
        writer.write("---END---");
        writer.newLine();
        writer.flush();
    }

    /**
     * close log file
     * @throws IOException if file unavailable
     */
    public void close() throws IOException {
        writer.close();
    }

    /**
     * Reads WAL and returns each entry in a list
     * @return list of entries
     * @throws IOException if file unavailable
     */
    public List<LogEntry> readAll() throws IOException {
        String line;
        List<LogEntry> log = new ArrayList<>();
        while ((line = reader.readLine()) != null) {
            if (line.equals("DELETE")) {
                String partition = reader.readLine();
                Long timestamp = Long.parseLong(reader.readLine());
                if (reader.readLine().equals("---END---")) {
                    log.add(new LogEntry(partition, timestamp));
                } else {
                    throw new CorruptedLogException("WAL is corrupted");
                }
            } else {
                String partition = reader.readLine();
                Long timestamp = Long.parseLong(reader.readLine());
                if (reader.readLine().equals("ACCESS")) {
                    String type = reader.readLine();
                    AccessType access;
                    if (type.equals("ENTRANCE")) access = AccessType.ENTRANCE;
                    else access = AccessType.EXIT;
                    String[] ids = reader.readLine().split("\\|", -1);
                    List<String> actorIds = new ArrayList<>(Arrays.asList(ids));
                    int numExcluded = Integer.parseInt(reader.readLine());
                    PartitionRecord cur = new PartitionRecord.AccessEvent(
                        partition,
                        timestamp,
                        access,
                        actorIds,
                        numExcluded
                    );
                    if (reader.readLine().equals("---END---")) {
                        log.add(new LogEntry(cur));
                    } else {
                        throw new CorruptedLogException("WAL is corrupted");
                    }
                } else {
                    String sourceId = reader.readLine();
                    String[] strReadings = reader.readLine().split("\\|", -1);
                    List<Double> readings = Arrays.stream(strReadings)
                        .map(Double::valueOf)
                        .collect(Collectors.toList());
                    PartitionRecord cur = new PartitionRecord.ReadingBatch(
                        partition,
                        timestamp,
                        sourceId,
                        readings
                    );
                    if (reader.readLine().equals("---END---")) {
                        log.add(new LogEntry(cur));
                    } else {
                        throw new CorruptedLogException("WAL is corrupted");
                    }
                }
            }
        }
        return log;
    }

    /**
     * Replays write ahead log
     * @throws IOException if file unavailable
     */
    public void replay(PartitionStore db) throws IOException {
        List<LogEntry> entries = readAll();
        for (int i = 0; i < entries.size(); i++) {
            LogEntry cur = entries.get(i);
            if (cur.getType() == Type.PUT) {
                //replay put entry
                PartitionRecord record = cur.getRecord();
                db.putRecord(record);
            } else {
                //replay delete entry
                String partition = cur.getPartition();
                long timestamp = cur.getTimeStamp();
                try {
                    db.deleteRecord(partition, timestamp);
                } catch (NoSuchElementException e) {}
            }
        }
    }
}
