package campusevents.model;

import java.util.Objects;

/**
 * Domain entity representing a registered campus participant.
 */
public class Participant {
    private final String id;
    private final String name;
    private final String email;
    private final ParticipantRole role;

    public Participant(String id, String name, String email, ParticipantRole role) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Participant ID cannot be blank.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Participant name cannot be blank.");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.email = email == null ? "" : email.trim();
        this.role = Objects.requireNonNull(role, "Participant role is required.");
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public ParticipantRole getRole() {
        return role;
    }

    @Override
    public String toString() {
        return String.format("%s (%s, %s)", name, id, role);
    }
}
