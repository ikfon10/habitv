package com.dabi.habitv.core.mgr;

import com.dabi.habitv.api.plugin.api.PluginProviderInterface;
import com.dabi.habitv.api.plugin.dto.CategoryDTO;
import com.dabi.habitv.api.plugin.dto.EpisodeDTO;
import com.dabi.habitv.api.plugin.holder.DownloaderPluginHolder;
import com.dabi.habitv.api.plugin.holder.ExporterPluginHolder;
import com.dabi.habitv.api.plugin.holder.ProviderPluginHolder;
import com.dabi.habitv.api.plugin.pub.Publisher;
import com.dabi.habitv.core.dao.DlErrorDAO;
import com.dabi.habitv.core.dao.DownloadedDAO;
import com.dabi.habitv.core.dao.EpisodeExportState;
import com.dabi.habitv.core.dao.ExportDAO;
import com.dabi.habitv.core.event.EpisodeStateEnum;
import com.dabi.habitv.core.event.RetrieveEvent;
import com.dabi.habitv.core.event.SearchEvent;
import com.dabi.habitv.core.event.SearchStateEnum;
import com.dabi.habitv.core.task.DownloadTask;
import com.dabi.habitv.core.task.ExportTask;
import com.dabi.habitv.core.task.RetrieveTask;
import com.dabi.habitv.core.task.SearchTask;
import com.dabi.habitv.core.task.TaskAdResult;
import com.dabi.habitv.core.task.TaskAdder;
import com.dabi.habitv.core.task.TaskListener;
import com.dabi.habitv.core.task.TaskMgr;
import com.dabi.habitv.core.task.TaskMgrListener;
import com.dabi.habitv.core.task.TaskState;
import com.dabi.habitv.core.task.TaskTypeEnum;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class EpisodeManager extends AbstractManager implements TaskAdder {

    private final TaskMgr<RetrieveTask, Object> retrieveMgr;

    private final TaskMgr<DownloadTask, Object> downloadMgr;

    private final TaskMgr<ExportTask, Object> exportMgr;

    private final TaskMgr<SearchTask, Object> searchMgr;

    private final DownloaderPluginHolder downloader;

    private final ExporterPluginHolder exporter;

    private final Publisher<RetrieveEvent> retrievePublisher;

    private final Publisher<SearchEvent> searchPublisher;

    private final Set<Integer> runningRetrieveTasks = new HashSet<>();

    private final Map<EpisodeDTO, Integer> downloadAttempts = new HashMap<>();

    private final ExportDAO exportDAO;

    private final Integer maxAttempts;

    EpisodeManager(
            final DownloaderPluginHolder downloader,
            final ExporterPluginHolder exporter,
            final ProviderPluginHolder providerPluginHolder,
            final Map<String, Integer> taskName2PoolSize,
            final Integer maxAttempts,
            String appDir) {
        super(providerPluginHolder);
        exportDAO = new ExportDAO(appDir);
        // task mgrs
        retrieveMgr = new TaskMgr<RetrieveTask, Object>(
                TaskTypeEnum.retrieve.getPoolSize(taskName2PoolSize),
                buildRetrieveTaskMgrListener(),
                taskName2PoolSize);
        downloadMgr = new TaskMgr<DownloadTask, Object>(
                TaskTypeEnum.download.getPoolSize(taskName2PoolSize),
                buildDownloadTaskMgrListener(),
                taskName2PoolSize);
        exportMgr = new TaskMgr<ExportTask, Object>(
                TaskTypeEnum.export.getPoolSize(taskName2PoolSize), buildExportTaskMgrListener(), taskName2PoolSize);
        searchMgr = new TaskMgr<SearchTask, Object>(
                TaskTypeEnum.search.getPoolSize(taskName2PoolSize), buildSearchTaskMgrListener(), taskName2PoolSize);
        // publisher
        retrievePublisher = new Publisher<>();
        searchPublisher = new Publisher<>();
        this.downloader = downloader;
        this.exporter = exporter;
        this.maxAttempts = maxAttempts;
    }

    void retrieveEpisode(final Map<String, CategoryDTO> categoriesToGrab) {
        Collection<PluginProviderInterface> providerPlugins =
                getProviderPluginHolder().getPlugins();
        searchPublisher.addNews(new SearchEvent(SearchStateEnum.STARTING, String.valueOf(providerPlugins.size())));
        boolean oneTask = false;
        for (final PluginProviderInterface provider : providerPlugins) {
            CategoryDTO categoryPlugin = categoriesToGrab.get(provider.getName());
            if (categoryPlugin != null) {
                final Set<CategoryDTO> categories = categoryPlugin.getSubCategories();
                if (categories != null && !categories.isEmpty()) {
                    searchMgr.addTask(
                            categories,
                            new SearchTask(
                                    provider,
                                    categories,
                                    this,
                                    searchPublisher,
                                    retrievePublisher,
                                    downloader,
                                    exporter));
                    oneTask = true;
                } else {
                    searchPublisher.addNews(new SearchEvent(provider.getName(), SearchStateEnum.DONE));
                }
            }
        }
        if (!oneTask) {
            searchPublisher.addNews(new SearchEvent(SearchStateEnum.ALL_SEARCH_DONE));
        }
    }

    private TaskMgrListener buildExportTaskMgrListener() {
        return new TaskMgrListener() {

            @Override
            public void onFailed(final Throwable throwable) {
                searchPublisher.addNews(new SearchEvent(SearchStateEnum.ERROR, throwable));
            }

            @Override
            public void onAllTreatmentDone() {}
        };
    }

    private TaskMgrListener buildDownloadTaskMgrListener() {
        return new TaskMgrListener() {

            @Override
            public void onFailed(final Throwable throwable) {
                searchPublisher.addNews(new SearchEvent(SearchStateEnum.ERROR, throwable));
            }

            @Override
            public void onAllTreatmentDone() {}
        };
    }

    private TaskMgrListener buildRetrieveTaskMgrListener() {
        return new TaskMgrListener() {

            @Override
            public void onFailed(final Throwable throwable) {
                searchPublisher.addNews(new SearchEvent(SearchStateEnum.ERROR, throwable));
            }

            @Override
            public void onAllTreatmentDone() {
                searchPublisher.addNews(new SearchEvent(SearchStateEnum.ALL_RETRIEVE_DONE));
            }
        };
    }

    private TaskMgrListener buildSearchTaskMgrListener() {
        return new TaskMgrListener() {

            @Override
            public void onFailed(final Throwable throwable) {}

            @Override
            public void onAllTreatmentDone() {
                searchPublisher.addNews(new SearchEvent(SearchStateEnum.ALL_SEARCH_DONE));
            }
        };
    }

    @Override
    public TaskAdResult addDownloadTask(final DownloadTask downloadTask, final String channel) {
        downloadMgr.addTask(downloadTask.getEpisode(), downloadTask, channel);
        return new TaskAdResult(TaskState.ADDED);
    }

    private synchronized boolean isRetrieveTaskAdded(final RetrieveTask retrieveTask) {
        return runningRetrieveTasks.contains(retrieveTask.getEpisode().hashCode());
    }

    @Override
    public TaskAdResult addRetrieveTask(final RetrieveTask retrieveTask) {
        final TaskState state;
        if (!isRetrieveTaskAdded(retrieveTask)) {
            final Integer attemptsM = downloadAttempts.get(retrieveTask.getEpisode());
            final Integer attempts = (attemptsM == null) ? 0 : attemptsM;

            retrieveTask.setListener(new TaskListener() {

                @Override
                public void onTaskEnded() {
                    runningRetrieveTasks.remove(retrieveTask.getEpisode().hashCode());
                    downloadAttempts.remove(retrieveTask.getEpisode());
                }

                @Override
                public void onTaskFailed() {
                    runningRetrieveTasks.remove(retrieveTask.getEpisode().hashCode());
                    int newAttempts = attempts + 1;
                    downloadAttempts.put(retrieveTask.getEpisode(), newAttempts);
                    if (tooManyAttempts(newAttempts)) {
                        // reinit counter
                        downloadAttempts.remove(retrieveTask.getEpisode());
                        (new DlErrorDAO())
                                .addDownloadErrorFiles(retrieveTask.getEpisode().getFullNameNoNum());
                        retrievePublisher.addNews(
                                new RetrieveEvent(retrieveTask.getEpisode(), EpisodeStateEnum.TO_MANY_FAILED));
                    }
                }
            });
            runningRetrieveTasks.add(retrieveTask.getEpisode().hashCode());
            retrieveMgr.addTask(retrieveTask.getEpisode(), retrieveTask);
            state = TaskState.ADDED;
        } else {
            state = TaskState.ALREADY_ADD;
        }
        return new TaskAdResult(state);
    }

    private boolean tooManyAttempts(final Integer attempts) {
        return maxAttempts != null && attempts >= maxAttempts;
    }

    @Override
    public TaskAdResult addExportTask(final ExportTask exportTask, final String category) {
        exportMgr.addTask(exportTask.getEpisode(), exportTask, category);
        final EpisodeExportState episodeExportState =
                new EpisodeExportState(exportTask.getEpisode(), exportTask.getRank());
        exportDAO.addExportStep(episodeExportState);
        exportTask.setListener(new TaskListener() {

            @Override
            public void onTaskEnded() {
                exportDAO.removeExportStep(episodeExportState);
            }

            @Override
            public void onTaskFailed() {}
        });
        return new TaskAdResult(TaskState.ADDED);
    }

    public Publisher<RetrieveEvent> getRetrievePublisher() {
        return retrievePublisher;
    }

    public Publisher<SearchEvent> getSearchPublisher() {
        return searchPublisher;
    }

    void forceEnd() {
        exportMgr.shutdownNow();
        retrieveMgr.shutdownNow();
        searchMgr.shutdownNow();
    }

    void reTryExport() {
        reTryExport(null);
    }

    public void reTryExport(List<String> pluginList) {
        Collection<EpisodeExportState> exportSteps = exportDAO.loadExportStep();
        if (!exportSteps.isEmpty()) {
            getSearchPublisher().addNews(new SearchEvent(SearchStateEnum.RESUME_EXPORT));
        }
        for (final EpisodeExportState episodeExportState : exportSteps) {
            final String channel = episodeExportState.getEpisode().getCategory().getPlugin();

            if (pluginList == null || pluginList.isEmpty() || pluginList.contains(channel)) {
                final DownloadedDAO dlDAO =
                        new DownloadedDAO(episodeExportState.getEpisode().getCategory(), downloader.getIndexDir());
                final RetrieveTask retrieveTask = new RetrieveTask(
                        episodeExportState.getEpisode(),
                        retrievePublisher,
                        this,
                        exporter,
                        getProviderPluginHolder().getPlugin(channel),
                        downloader,
                        dlDAO,
                        false);
                retrieveTask.setEpisodeExportState(episodeExportState);
                addRetrieveTask(retrieveTask);
            }
        }
    }

    public boolean hasExportToResume() {
        return !exportDAO.loadExportStep().isEmpty();
    }

    public void clearExport() {
        exportDAO.init();
    }

    public void setDownloaded(EpisodeDTO episode) {
        final DownloadedDAO dlDAO = new DownloadedDAO(episode.getCategory(), downloader.getIndexDir());
        dlDAO.addDownloadedFiles(true, episode);
    }

    public void restart(EpisodeDTO episode, boolean exportOnly) {
        if (episode != null) {
            final DownloadedDAO dlDAO = new DownloadedDAO(episode.getCategory(), downloader.getIndexDir());
            final RetrieveTask retrieveTask = new RetrieveTask(
                    episode,
                    retrievePublisher,
                    this,
                    exporter,
                    getProviderPluginHolder()
                            .getPlugin(episode.getCategory().getPlugin(), (PluginProviderInterface) null),
                    downloader,
                    dlDAO,
                    true);
            if (exportOnly) {
                retrieveTask.setEpisodeExportState(new EpisodeExportState(episode, 0));
            }
            addRetrieveTask(retrieveTask);
        }
    }

    public Set<EpisodeDTO> findEpisodeByCategory(CategoryDTO category) {
        if (category == null || category.getPlugin() == null) {
            return Collections.emptySet();
        }
        return getProviderPluginHolder().getPlugin(category.getPlugin()).findEpisode(category);
    }

    public Set<String> findDownloadedEpisodes(CategoryDTO category) {
        final DownloadedDAO dlDAO = new DownloadedDAO(category, downloader.getIndexDir());
        return dlDAO.findDownloadedFiles();
    }

    public void cancelTask(EpisodeDTO episode) {
        retrieveMgr.cancelTask(episode);
        downloadMgr.cancelTask(episode);
        exportMgr.cancelTask(episode);
    }
}
