package ECORoutePES22.ECORoute.model.Reports.votes;

import java.io.Serializable;
import java.util.Objects;

public class VoteId implements Serializable {

    private Long reportId;
    private String author;

    public VoteId() {}

    public VoteId(Long reportId, String author) {
        this.reportId = reportId;
        this.author = author;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        VoteId voteId = (VoteId) o;
        return Objects.equals(reportId, voteId.reportId) &&
                Objects.equals(author, voteId.author);
    }

    @Override
    public int hashCode() {
        return Objects.hash(reportId, author);
    }
}
