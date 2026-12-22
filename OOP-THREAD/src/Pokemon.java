public class Pokemon {
    private final int idPoke;
    private final String nama;
    private final int level;
    private final String type;
    private final String weakness;
    private final String deskripsi;

    public Pokemon(int idPoke, String nama, int level, String type, String weakness, String deskripsi) {
        this.idPoke = idPoke;
        this.nama = nama;
        this.level = level;
        this.type = type;
        this.weakness = weakness;
        this.deskripsi = deskripsi;
    }

    public int getIdPoke() { return idPoke; }
    public String getNama() { return nama; }
    public int getLevel() { return level; }
    public String getType() { return type; }
    public String getWeakness() { return weakness; }
    public String getDeskripsi() { return deskripsi; }
}