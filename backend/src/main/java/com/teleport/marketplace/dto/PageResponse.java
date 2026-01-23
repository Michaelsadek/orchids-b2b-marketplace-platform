package com.teleport.marketplace.dto;

import lombok.*;

import java.util.List;

public class PageResponse<T> {
    private List<T> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean first;
    private boolean last;

    public List<T> getContent() {
        return content;
    }

    public void setContent(List<T> content) {
        this.content = content;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public long getTotalElements() {
        return totalElements;
    }

    public void setTotalElements(long totalElements) {
        this.totalElements = totalElements;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    public boolean isFirst() {
        return first;
    }

    public void setFirst(boolean first) {
        this.first = first;
    }

    public boolean isLast() {
        return last;
    }

    public void setLast(boolean last) {
        this.last = last;
    }

    public static <T> PageResponseBuilder<T> builder() {
        return new PageResponseBuilder<>();
    }

    public static class PageResponseBuilder<T> {
        private PageResponse<T> response = new PageResponse<>();

        public PageResponseBuilder<T> content(List<T> c) {
            response.content = c;
            return this;
        }

        public PageResponseBuilder<T> page(int p) {
            response.page = p;
            return this;
        }

        public PageResponseBuilder<T> size(int s) {
            response.size = s;
            return this;
        }

        public PageResponseBuilder<T> totalElements(long t) {
            response.totalElements = t;
            return this;
        }

        public PageResponseBuilder<T> totalPages(int t) {
            response.totalPages = t;
            return this;
        }

        public PageResponseBuilder<T> first(boolean f) {
            response.first = f;
            return this;
        }

        public PageResponseBuilder<T> last(boolean l) {
            response.last = l;
            return this;
        }

        public PageResponse<T> build() {
            return response;
        }
    }
}
