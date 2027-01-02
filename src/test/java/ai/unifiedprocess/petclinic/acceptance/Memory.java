package ai.unifiedprocess.petclinic.acceptance;

import java.util.Map;

/** What the steps of one scenario tell each other. */
class Memory {

    /** The number of "this owner" or "this pet". */
    private Long ownerId;
    private Long petId;

    /** The records before the last attempt to save. */
    private Map<String, Object> recordsBeforeSave;
    private Map<String, String> entriesBeforeSave;

    /** The details that were stored at the start of a correction, with the one change that the scenario makes. */
    private Map<String, String> detailsWithChange;

    Long ownerId() {
        return ownerId;
    }

    void ownerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    Long petId() {
        return petId;
    }

    void petId(Long petId) {
        this.petId = petId;
    }

    Map<String, String> detailsWithChange() {
        return detailsWithChange;
    }

    void detailsWithChange(Map<String, String> detailsWithChange) {
        this.detailsWithChange = detailsWithChange;
    }

    Map<String, Object> recordsBeforeSave() {
        return recordsBeforeSave;
    }

    Map<String, String> entriesBeforeSave() {
        return entriesBeforeSave;
    }

    void beforeSave(Map<String, Object> records, Map<String, String> entries) {
        this.recordsBeforeSave = records;
        this.entriesBeforeSave = entries;
    }
}
