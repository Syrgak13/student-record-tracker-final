public class ImportResult {
    private final int added;
    private final int updated;
    private final int skipped;

    public ImportResult(int added, int updated, int skipped) {
        this.added = added;
        this.updated = updated;
        this.skipped = skipped;
    }

    public int getAdded() {
        return added;
    }

    public int getUpdated() {
        return updated;
    }

    public int getSkipped() {
        return skipped;
    }

    public int getProcessed() {
        return added + updated;
    }
}
