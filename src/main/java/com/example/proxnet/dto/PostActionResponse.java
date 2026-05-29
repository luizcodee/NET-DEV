package com.example.proxnet.dto;

public class PostActionResponse {
    private long count;
    private boolean liked;

    public PostActionResponse() {}

    public PostActionResponse(long count, boolean liked) {
        this.count = count;
        this.liked = liked;
    }

    public long getCount() {
        return count;
    }

    public void setCount(long count) {
        this.count = count;
    }

    public boolean isLiked() {
        return liked;
    }

    public void setLiked(boolean liked) {
        this.liked = liked;
    }
}
