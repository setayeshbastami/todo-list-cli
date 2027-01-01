package ir.aut.todolist.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ir.aut.todolist.model.Priority;
import ir.aut.todolist.model.RejectedException;
import ir.aut.todolist.model.Rejection;
import ir.aut.todolist.model.TaskStatus;
import ir.aut.todolist.service.repository.DataAccessException;
import ir.aut.todolist.service.repository.TaskListRepository;
import ir.aut.todolist.service.repository.TaskRepository;
import ir.aut.todolist.service.repository.UserRepository;
import ir.aut.todolist.storage.InMemoryTaskListRepository;
import ir.aut.todolist.storage.InMemoryTaskRepository;
import java.time.Clock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

class DataAccessFailureTest {
    private static final Long ID = 1L;
    private static final TaskDraft DRAFT = new TaskDraft("bread", Priority.LOW);

    private final Session session = new Session();

    @BeforeEach
    void logIn() {
        session.open(ID);
    }

    @Test
    void userServiceReportsBrokenStorage() {
        UserService service = new UserService(BrokenRepository.of(UserRepository.class), session);

        assertBroken(() -> service.register("sara", "secret12"));
        assertBroken(() -> service.login("sara", "secret12"));
    }

    @Test
    void listServiceReportsBrokenStorage() {
        ListService service = listService(
                BrokenRepository.of(TaskListRepository.class),
                BrokenRepository.of(TaskRepository.class));

        assertBroken(() -> service.create("work"));
        assertBroken(service::findSummaries);
        assertBroken(() -> service.delete(ID));
    }

    @Test
    void taskServiceReportsBrokenStorage() {
        TaskService service = taskService(
                BrokenRepository.of(TaskListRepository.class),
                BrokenRepository.of(TaskRepository.class));

        assertBroken(() -> service.add(ID, DRAFT));
        assertBroken(() -> service.findByList(ID));
        assertBroken(service::findOverdue);
        assertBroken(() -> service.find(ID));
        assertBroken(() -> service.findEditableDetails(ID));
        assertBroken(() -> service.edit(ID, DRAFT));
        assertBroken(() -> service.editKeepingDeadline(ID, DRAFT));
        assertBroken(() -> service.changeStatus(ID, TaskStatus.DONE));
        assertBroken(() -> service.delete(ID));
    }

    @Test
    void emptyStorageIsNotReportedAsBroken() {
        ListService lists = listService(
                new InMemoryTaskListRepository(), new InMemoryTaskRepository());
        TaskService tasks = taskService(
                new InMemoryTaskListRepository(), new InMemoryTaskRepository());

        assertTrue(lists.findSummaries().isEmpty());
        assertTrue(tasks.findOverdue().isEmpty());
        assertNotFound(() -> lists.delete(ID));
        assertNotFound(() -> tasks.find(ID));
    }

    private ListService listService(TaskListRepository lists, TaskRepository tasks) {
        return new ListService(lists, tasks, new OwnedLists(lists, session), session);
    }

    private TaskService taskService(TaskListRepository lists, TaskRepository tasks) {
        return new TaskService(
                tasks, new OwnedLists(lists, session), session, Clock.systemDefaultZone());
    }

    private static void assertBroken(Executable operation) {
        assertThrows(DataAccessException.class, operation);
    }

    private static void assertNotFound(Executable operation) {
        RejectedException rejected = assertThrows(RejectedException.class, operation);
        assertEquals(Rejection.NOT_FOUND, rejected.getReason());
    }
}
