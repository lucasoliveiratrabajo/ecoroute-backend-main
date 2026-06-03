package ECORoutePES22.ECORoute.model.Reports.response;

import ECORoutePES22.ECORoute.ExceptionHandler.exception.NotFoundException;
import ECORoutePES22.ECORoute.model.Reports.Report;
import ECORoutePES22.ECORoute.model.Reports.ReportInfo;

import java.util.Date;

public class ResponseReportInfo {
    public String author;
    public Date publication_hour;
    public Date publication_date;
    public String information;
    //public Integer votes;

    public ResponseReportInfo(Report report, ReportInfo reportInfo) {
        information = reportInfo.getInformation();
        publication_hour = reportInfo.getPublication_hour();
        publication_date = reportInfo.getPublication_date();
        //votes = reportInfo.getVotes();
        author = report.getAuthorEmail();
    };
}
