package ir.aut.todolist.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ir.aut.todolist.model.Priority;
import ir.aut.todolist.model.Task;
import ir.aut.todolist.model.TaskDetails;
import ir.aut.todolist.model.TaskStatus;
import ir.aut.todolist.model.TaskTitle;
import ir.aut.todolist.service.repository.TaskRepository;
import java.util.List;
import org.junit.jupiter.api.Test;

abstract class TaskRepositoryContract {
    private static final Long LIST = 7L;
    private static final Long OTHER_LIST = 8L;
    private static final Long UNKNOWN_ID = 303L;

    private final TaskRepository tasks = createRepository();

    abstract TaskRepository createRepository();

    @Test
    void givesNewIdEveryTime() {
        assertNotEquals(tasks.nextId(), tasks.nextId());
    }

    @Test
    void findsSavedTaskById() {
        Long id = save(LIST, "bread");

        Task found = tasks.findById(id).orElseThrow();

        assertEquals(id, found.getId());
        assertEquals(LIST, found.getListId());
        assertEquals(new TaskTitle("bread"), found.getDetails().getTitle());
        assertFalse(found.isDone());
    }

    @Test
    void returnsEmptyForUnknownId() {
        assertTrue(tasks.findById(UNKNOWN_ID).isEmpty());
    }

    @Test
    void keepsSavedChangesOfOneTaskOnly() {
        Long changed = save(LIST, "bread");
        Long other = save(LIST, "milk");
        Task task = tasks.findById(changed).orElseThrow();
        task.edit(details("fruit"));
        task.changeStatus(TaskStatus.DONE);

        tasks.save(task);

        Task changedTask = tasks.findById(changed).orElseThrow();
        Task otherTask = tasks.findById(other).orElseThrow();
        assertEquals(new TaskTitle("fruit"), changedTask.getDetails().getTitle());
        assertTrue(changedTask.isDone());
        assertEquals(new TaskTitle("milk"), otherTask.getDetails().getTitle());
        assertFalse(otherTask.isDone());
        assertEquals(List.of(changed, other), findIds(LIST));
    }

    @Test
    void findsTasksOfOneListInOrderOfId() {
        Long first = tasks.nextId();
        Long second = tasks.nextId();
        tasks.save(new Task(second, LIST, details("milk")));
        tasks.save(new Task(first, LIST, details("bread")));
        save(OTHER_LIST, "homework");

        assertEquals(List.of(first, second), findIds(LIST));
    }

    @Test
    void returnsEmptyListForListWithoutTasks() {
        save(OTHER_LIST, "homework");

        assertTrue(tasks.findByList(LIST).isEmpty());
    }

    @Test
    void deletesOnlyGivenTask() {
        Long deleted = save(LIST, "bread");
        Long kept = save(LIST, "milk");

        tasks.delete(deleted);

        assertTrue(tasks.findById(deleted).isEmpty());
        assertEquals(List.of(kept), findIds(LIST));
    }

    @Test
    void changesNothingWhenDeletedIdIsUnknown() {
        Long id = save(LIST, "bread");

        tasks.delete(UNKNOWN_ID);

        assertEquals(List.of(id), findIds(LIST));
    }

    @Test
    void neverGivesIdOfDeletedTaskAgain() {
        Long deleted = save(LIST, "bread");

        tasks.delete(deleted);

        assertNotEquals(deleted, tasks.nextId());
    }

    private Long save(Long listId, String title) {
        Long id = tasks.nextId();
        tasks.save(new Task(id, listId, details(title)));
        return id;
    }

    private static TaskDetails details(String title) {
        return new TaskDetails(new TaskTitle(title), Priority.LOW);
    }

    private List<Long> findIds(Long listId) {
        return tasks.findByList(listId).stream().map(Task::getId).toList();
    }
}
