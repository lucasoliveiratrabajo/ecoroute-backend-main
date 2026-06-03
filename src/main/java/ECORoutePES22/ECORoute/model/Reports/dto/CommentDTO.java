package ECORoutePES22.ECORoute.model.Reports.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public class CommentDTO {
    @Schema(example = "email author (your own), not necessary")
    private String author;

    @NotNull
    @Schema(example = "Comment text")
    private String comment;

    public CommentDTO() {}

    public CommentDTO(String author, String comment) {
        this.author = author;
        this.comment = comment;
    }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}
