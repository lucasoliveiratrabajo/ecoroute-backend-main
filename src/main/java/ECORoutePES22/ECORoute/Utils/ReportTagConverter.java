package ECORoutePES22.ECORoute.Utils;

import ECORoutePES22.ECORoute.model.Reports.tags.ReportTag;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class ReportTagConverter implements AttributeConverter<ReportTag, String> {

    @Override
    public String convertToDatabaseColumn(ReportTag reportTag) {
        if (reportTag == null) {
            return null;
        }
        // This returns the string value that matches your PostgreSQL ENUM definition
        return reportTag.name();
    }

    @Override
    public ReportTag convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        return ReportTag.valueOf(dbData);
    }
}