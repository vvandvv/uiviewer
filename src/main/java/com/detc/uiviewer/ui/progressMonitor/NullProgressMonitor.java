package com.detc.uiviewer.ui.progressMonitor;

public class NullProgressMonitor implements IProgressMonitor {
    @Override
    public void subTask(String taskName) {
        System.out.println("console line : " + taskName);
    }
}
