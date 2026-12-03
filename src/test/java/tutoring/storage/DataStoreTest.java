package tutoring.storage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tutoring.model.GroupSession;
import tutoring.model.Session;
import tutoring.model.Subject;
import tutoring.model.TimeSlot;
import tutoring.model.Tutee;
import tutoring.model.Tutor;
import tutoring.model.User;
import tutoring.service.Matcher;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Tests for saving and loading.
// @TempDir gives each test a new empty folder, so the tests never touch the real data.
public class DataStoreTest {

    @TempDir
    File tempFolder;

    @Test
    public void savedUsersCanBeLoadedBack() {
        Tutor tutor = new Tutor(1, "Kofi Mensah", "kofi@example.com", "pass123");
        tutor.addSubject(new Subject("CS213", "Object-Oriented Programming"));
        Tutee tutee = new Tutee(2, "Ama Owusu", "ama@example.com", "pass456");

        List<User> users = new ArrayList<>();
        users.add(tutor);
        users.add(tutee);

        DataStore store = new DataStore(tempFolder.getPath());
        store.saveAll(users, new ArrayList<>());
        store.loadAll();
        List<User> loaded = store.getUsers();

        assertEquals(2, loaded.size());
        assertEquals("Kofi Mensah", loaded.get(0).getName());
        assertEquals("Tutor", loaded.get(0).getRole());
        assertEquals("Ama Owusu", loaded.get(1).getName());
        assertEquals("Tutee", loaded.get(1).getRole());
        assertEquals("pass456", loaded.get(1).getPasswordHash());

        Tutor loadedTutor = (Tutor) loaded.get(0);
        assertEquals(1, loadedTutor.getSubjects().size());
    }

    @Test
    public void savedSessionsCanBeLoadedBack() throws Exception {
        Subject oop = new Subject("CS213", "Object-Oriented Programming");
        Tutor tutor = new Tutor(1, "Kofi Mensah", "kofi@example.com", "pass123");
        tutor.addSubject(oop);
        Tutee tutee = new Tutee(2, "Ama Owusu", "ama@example.com", "pass456");

        TimeSlot slot = new TimeSlot("Monday", "10:00", "11:00");
        GroupSession group = new GroupSession(1, "BOOKED", tutor, oop, slot, 4);
        group.addTutee(tutee);

        List<User> users = new ArrayList<>();
        users.add(tutor);
        users.add(tutee);
        List<Session> sessions = new ArrayList<>();
        sessions.add(group);

        DataStore store = new DataStore(tempFolder.getPath());
        store.saveAll(users, sessions);
        Matcher matcher = store.loadAll();

        assertEquals(1, matcher.getSessions().size());
        Session loaded = matcher.getSessions().get(0);
        assertTrue(loaded instanceof GroupSession);
        assertEquals(4, loaded.maxParticipants());
        assertEquals("CS213", loaded.getSubject().getCode());
        assertEquals("Kofi Mensah", loaded.getTutor().getName());
        assertEquals(1, loaded.getTutees().size());
        assertEquals("Ama Owusu", loaded.getTutees().get(0).getName());
    }

    @Test
    public void missingFilesGiveEmptyData() {
        DataStore store = new DataStore(tempFolder.getPath());
        Matcher matcher = store.loadAll();

        assertEquals(0, store.getUsers().size());
        assertEquals(0, matcher.getSessions().size());
    }

    @Test
    public void badLinesAreSkipped() throws IOException {
        FileWriter writer = new FileWriter(new File(tempFolder, "users.txt"));
        writer.write("TUTEE|1|Ama Owusu|ama@example.com|pass123|\n");
        writer.write("this line is broken\n");
        writer.write("TUTEE|not-a-number|Kwame|kwame@example.com|pass123|\n");
        writer.close();

        DataStore store = new DataStore(tempFolder.getPath());
        store.loadAll();

        // Only the one good line should be loaded.
        assertEquals(1, store.getUsers().size());
        assertEquals("Ama Owusu", store.getUsers().get(0).getName());
    }

    @Test
    public void sampleDataLoads() {
        DataStore store = new DataStore("sample-data");
        Matcher matcher = store.loadAll();

        assertEquals(6, store.getUsers().size());
        assertEquals(4, matcher.getSessions().size());
    }
}
