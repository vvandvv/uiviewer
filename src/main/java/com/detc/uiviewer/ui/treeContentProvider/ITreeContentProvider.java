package com.detc.uiviewer.ui.treeContentProvider;

public interface ITreeContentProvider {
    Object[] getElements(Object var1);

    Object[] getChildren(Object var1);

    Object getParent(Object var1);

    boolean hasChildren(Object var1);
}