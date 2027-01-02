package ai.unifiedprocess.petclinic.shared.domain;

public class RecordNotFoundException extends UserMessageException {

    public RecordNotFoundException(String record, long id) {
        super("%s not found with id %d".formatted(record, id));
    }
}
