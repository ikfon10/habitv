package com.dabi.habitv.core.task;


public interface TaskAdder {

	TaskAdResult addRetrieveTask(RetrieveTask retrieveTask);

	TaskAdResult addExportTask(ExportTask exportTask, String category);

	TaskAdResult addDownloadTask(DownloadTask downloadTask, String channel);

}
