package com.dabi.habitv.core.task;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import com.dabi.habitv.api.plugin.exception.TechnicalException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TaskMgrTest {

    private TaskMgr<AbstractTask<Object>, Object> taskMgr;

    private int test1 = 0;

    private int test2 = 0;

    private boolean allTreatmentDone;

    @BeforeAll
    public static void setUpBeforeClass() throws Exception {}

    @AfterAll
    public static void tearDownAfterClass() throws Exception {}

    @BeforeEach
    public void setUp() throws Exception {}

    @AfterEach
    public void tearDown() throws Exception {}

    private void buildSimultaneousTask(final int taskNb, final String cat, final String cat2, final boolean shutdown) {
        final Map<String, Integer> poolsSize = new HashMap<String, Integer>();
        poolsSize.put(cat, 1);
        if (cat != null && !cat.equals(cat2)) {
            poolsSize.put(cat2, 2);
        }
        taskMgr = new TaskMgr<AbstractTask<Object>, Object>(
                taskNb,
                new TaskMgrListener() {

                    @Override
                    public void onAllTreatmentDone() {
                        allTreatmentDone = true;
                    }

                    @Override
                    public void onFailed(final Throwable throwable) {
                        allTreatmentDone = false;
                    }
                },
                poolsSize) {};
        AbstractTask<Object> task = new AbstractTaskForTest() {

            @Override
            protected Object doCall() {
                test2 = 0;
                try {
                    Thread.sleep(500);
                } catch (final InterruptedException e) {
                    fail();
                }
                if (test2 == 0) {
                    test1++;
                } else {
                    test1 = -1;
                }
                return null;
            }

            @Override
            protected void failed(final Throwable e) {
                taskMgr.shutdownNow();
                throw new TechnicalException(e);
            }

            @Override
            public String toString() {
                return "task1";
            }

            @Override
            protected void canceled() {}
        };
        if (cat == null) {
            taskMgr.addTask(task, task);
        } else {
            taskMgr.addTask(task, task, cat);
        }
        task = new AbstractTaskForTest() {

            @Override
            protected Object doCall() {
                try {
                    Thread.sleep(100);
                } catch (final InterruptedException e) {
                    fail();
                }
                test2++;
                return null;
            }

            @Override
            protected void failed(final Throwable e) {
                taskMgr.shutdownNow();
                throw new TechnicalException(e);
            }

            @Override
            public String toString() {
                return "task2";
            }
        };
        if (cat2 == null) {
            taskMgr.addTask(task, task);
        } else {
            taskMgr.addTask(task, task, cat2);
        }
        if (shutdown) {
            taskMgr.shutdown(1000);
        }
    }

    @Test
    public final void canRunSimultaneusAsyncTask() {
        buildSimultaneousTask(2, null, null, true);
        assertEquals(1, test2);
        assertEquals(-1, test1);
    }

    @Test
    public final void canRunOnly1TaskSimulta() {
        buildSimultaneousTask(1, null, null, true);
        assertEquals(1, test2);
        assertEquals(1, test1);
    }

    @Test
    public final void canRunOnly1TaskSimultaOnSameCategort() {
        buildSimultaneousTask(1, "cat", "cat", true);
        assertEquals(1, test2);
        assertEquals(1, test1);
    }

    @Test
    public final void canRunSimultaneusAsyncTaskOnDifferentThreadPoolExecutor() {
        // 2 differents category for 2 PoolExecutor
        buildSimultaneousTask(1, "1", "2", true);
        assertEquals(1, test2);
        assertEquals(-1, test1);
    }

    private void buildSimultaneousTaskWithError(final int taskNb, final String cat, final String cat2) {
        // Ensure both tasks are submitted before task1 fails and calls shutdownNow(), otherwise
        // the second submit can hit a terminated pool (RejectedExecutionException).
        final CountDownLatch bothTasksSubmitted = new CountDownLatch(1);
        taskMgr = new TaskMgr<AbstractTask<Object>, Object>(
                taskNb,
                new TaskMgrListener() {

                    @Override
                    public void onAllTreatmentDone() {
                        allTreatmentDone = true;
                    }

                    @Override
                    public void onFailed(final Throwable throwable) {
                        allTreatmentDone = false;
                    }
                },
                null) {};
        AbstractTask<Object> task = new AbstractTaskForTest() {

            @Override
            protected Object doCall() {
                try {
                    if (!bothTasksSubmitted.await(30, TimeUnit.SECONDS)) {
                        throw new TechnicalException("timeout waiting for second task submission");
                    }
                } catch (final InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new TechnicalException(e);
                }
                throw new TechnicalException("error");
            }

            @Override
            protected void failed(final Throwable e) {
                taskMgr.shutdownNow();
                throw new TechnicalException(e);
            }

            @Override
            public String toString() {
                return "task1";
            }
        };
        if (cat == null) {
            taskMgr.addTask(task, task);
        } else {
            taskMgr.addTask(task, task, cat);
        }
        task = new AbstractTaskForTest() {

            @Override
            protected Object doCall() {
                try {
                    Thread.sleep(100);
                } catch (final InterruptedException e) {
                    fail();
                }
                test2++;
                return null;
            }

            @Override
            protected void failed(final Throwable e) {
                taskMgr.shutdownNow();
                throw new TechnicalException(e);
            }

            @Override
            public String toString() {
                return "task2";
            }
        };
        if (cat2 == null) {
            taskMgr.addTask(task, task);
        } else {
            taskMgr.addTask(task, task, cat2);
        }
        bothTasksSubmitted.countDown();
        taskMgr.shutdown(1000);
    }

    @Test
    public final void stopOnTechnicalError() {
        buildSimultaneousTaskWithError(2, null, null);
        assertEquals(0, test2);
        assertEquals(0, test1);
    }

    @Test
    public final void indicateWhenAllTreatmentAreDone() {
        buildSimultaneousTask(2, null, null, false);
        assertFalse(allTreatmentDone);
        try {
            Thread.sleep(1000);
        } catch (final InterruptedException e) {
            fail();
        }
        assertTrue(allTreatmentDone);
        taskMgr.shutdown(0);
    }
}
