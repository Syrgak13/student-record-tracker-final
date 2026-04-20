import java.nio.file.Path;
import java.util.Locale;
import java.util.Optional;

public enum FileFormat {
    CSV("csv"),
    JSON("json");

    private final String extension;

    FileFormat(String extension) {
        this.extension = extension;
    }

    public String getExtension() {
        return extension;
    }

    public static Optional<FileFormat> fromInput(String value) {
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }

        String normalized = value.trim().toLowerCase(Locale.ROOT);
        if (normalized.startsWith(".")) {
            normalized = normalized.substring(1);
        }

        for (FileFormat format : values()) {
            if (format.name().equalsIgnoreCase(normalized) || format.extension.equalsIgnoreCase(normalized)) {
                return Optional.of(format);
            }
        }

        return Optional.empty();
    }

    public static Optional<FileFormat> fromPath(Path path) {
        String fileName = path.getFileName().toString();
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == fileName.length() - 1) {
            return Optional.empty();
        }

        return fromInput(fileName.substring(dotIndex + 1));
    }
}
