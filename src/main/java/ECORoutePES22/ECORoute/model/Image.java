package ECORoutePES22.ECORoute.model;

import jakarta.persistence.*;

@Entity
@Table(name = "images")
public class Image {

    @Id
    @GeneratedValue
    @Column(updatable = false)
    private Long id;

    @Lob
    @Column(nullable = false, updatable = false)
    private byte[] content;

    @Column(nullable = false, updatable = false)
    private String name;

    @Column(nullable = false, updatable = false)
    private String type;

    @Column(nullable = false, updatable = false)
    private boolean appDefault;

    public Image() {}

    public Image(byte[] content, String name, String type, boolean def) {
        this.content = content;
        this.name = name;
        this.type = type;
        appDefault = def;
    }

    public Long getId() { return id; }

    public byte[] getContent() { return content; }
    public void setContent(byte[] content) { this.content = content; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public boolean getAppDefault() { return appDefault; }

}
