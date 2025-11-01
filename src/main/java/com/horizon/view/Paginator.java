package com.horizon.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;

import java.util.function.Consumer;

public class Paginator extends HorizontalLayout {

    private final Button prev;
    private final Button next;
    final Span pageLabel;
    private int currentPage = 0;
    private int totalPages = 0;
    private final Consumer<Integer> pageChangeListener;

    public Paginator(Consumer<Integer> pageChangeListener) {
        this.pageChangeListener = pageChangeListener;
        prev = new Button("Previous", e -> onPrev());
        next = new Button("Next", e -> onNext());
        pageLabel = new Span();
        add(prev, pageLabel, next);
        updateControls();
    }

    private void onPrev() {
        if (currentPage > 0) {
            currentPage--;
            pageChangeListener.accept(currentPage);
            updateControls();
        }
    }

    private void onNext() {
        if (currentPage < totalPages - 1) {
            currentPage++;
            pageChangeListener.accept(currentPage);
            updateControls();
        }
    }

    public void setPage(int currentPage, int totalPages) {
        this.currentPage = currentPage;
        this.totalPages = totalPages;
        updateControls();
    }

    private void updateControls() {
        prev.setEnabled(currentPage > 0);
        next.setEnabled(currentPage < totalPages - 1);
        pageLabel.setText("Page " + (currentPage + 1) + " of " + totalPages);
    }
}
