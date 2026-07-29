package WAL;

/**
 * Thrown when the write-ahead log file is found to be corrupted — e.g. an
 * entry that was cut off mid-write (partial opcode, partial field) rather
 * than a clean end-of-file at an entry boundary.
 */
public class CorruptedLogException extends RuntimeException {

    public CorruptedLogException(String message) {
        super(message);
    }
    
}
