package api;

import java.util.Collections;
import java.util.List;

public class ApiResponse<T> {
    public boolean success;
    public T data;
    public String message;
    public Integer total;

    public static class PagedResult<T> {
        private final List<T> rows;
        private final int total;

        public PagedResult(List<T> rows, int total) {
            this.rows = rows != null ? rows : Collections.emptyList();
            this.total = total;
        }

        public List<T> getRows() {
            return rows;
        }

        public int getTotal() {
            return total;
        }
    }
}
