package ECORoutePES22.ECORoute.Utils;

import ECORoutePES22.ECORoute.model.Reports.tags.TransportTag;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class TransportTagConverter implements AttributeConverter<TransportTag, String> {

    @Override
    public String convertToDatabaseColumn(TransportTag transportTag) {
        if (transportTag == null) {
            return null;
        }
        return transportTag.name();
    }

    @Override
    public TransportTag convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        return TransportTag.valueOf(dbData);
    }
}
