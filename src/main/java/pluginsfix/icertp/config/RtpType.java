package pluginsfix.icertp.config;

public enum RtpType {
    NORMAL("normal"),
    FAR("far"),
    NEAR("near");

    private final String key;

    RtpType(String key) {
        this.key = key;
    }

    public String key() {
        return key;
    }
}
