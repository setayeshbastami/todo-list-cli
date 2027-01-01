package ir.aut.todolist.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ir.aut.todolist.model.ListName;
import ir.aut.todolist.model.Priority;
import ir.aut.todolist.model.RejectedException;
import ir.aut.todolist.model.Task;
import ir.aut.todolist.model.TaskList;
import ir.aut.todolist.model.TaskStatus;
import ir.aut.todolist.service.repository.TaskListRepository;
import ir.aut.todolist.storage.InMemoryTaskListRepository;
import ir.aut.todolist.storage.InMemoryTaskRepository;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SavedTaskChangesTest {
    private static final Long ID = 1L;
    private static final TaskDraft DRAFT = new TaskDraft("bread", Priority.LOW);

    private final List<Long> savedIds = new ArrayList<>();
    private TaskService service;

    @BeforeEach
    void addTask() {
        Session session = new Session();
        session.open(ID);
        TaskListRepository lists = new InMemoryTaskListRepository();
        lists.save(new TaskList(ID, ID, new ListName("work")));
        service = new TaskService(
                new RecordingTaskRepository(), new OwnedLists(lists, session),
                session, Clock.systemDefaultZone());
        service.add(ID, DRAFT);
        savedIds.clear();
    }

    @Test
    void savesEveryAcceptedChange() {
        service.edit(ID, DRAFT);
        service.editKeepingDeadline(ID, DRAFT);
        service.changeStatus(ID, TaskStatus.DONE);

        assertEquals(List.of(ID, ID, ID), savedIds);
    }

    @Test
    void savesNothingWhenChangeIsRejected() {
        TaskDraft invalidDraft = new TaskDraft("", Priority.LOW);

        assertThrows(RejectedException.class, () -> service.edit(ID, invalidDraft));
        assertThrows(RejectedException.class, () -> service.editKeepingDeadline(ID, invalidDraft));
        assertThrows(
                RejectedException.class, () -> service.changeStatus(ID, TaskStatus.NOT_DONE));

        assertEquals(List.of(), savedIds);
    }

    private class RecordingTaskRepository extends InMemoryTaskRepository {
        @Override
        public void save(Task task) {
            super.save(task);
            savedIds.add(task.getId());
        }
    }
}
