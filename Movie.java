/**
 * Represents a movie with bilingual English and Arabic titles.
 */
public class Movie {
    private String movieId;
    private String titleEn;
    private String titleAr;
    private String genre;
    private int durationMinutes;

    public Movie(String movieId, String titleEn, String titleAr, String genre, int durationMinutes) {
        if (movieId == null || movieId.trim().isEmpty()) {
            throw new IllegalArgumentException("Movie ID cannot be empty.");
        }
        if (titleEn == null || titleEn.trim().isEmpty()) {
            throw new IllegalArgumentException("English title cannot be empty.");
        }
        if (titleAr == null || titleAr.trim().isEmpty()) {
            throw new IllegalArgumentException("Arabic title cannot be empty.");
        }
        if (genre == null || genre.trim().isEmpty()) {
            throw new IllegalArgumentException("Genre cannot be empty.");
        }
        if (durationMinutes <= 0) {
            throw new IllegalArgumentException("Duration must be greater than 0.");
        }
        this.movieId = movieId.trim();
        this.titleEn = titleEn.trim();
        this.titleAr = titleAr.trim();
        this.genre = genre.trim();
        this.durationMinutes = durationMinutes;
    }

    public String getMovieId() {
        return movieId;
    }

    public void setMovieId(String movieId) {
        if (movieId == null || movieId.trim().isEmpty()) {
            throw new IllegalArgumentException("Movie ID cannot be empty.");
        }
        this.movieId = movieId.trim();
    }

    public String getTitleEn() {
        return titleEn;
    }

    public void setTitleEn(String titleEn) {
        if (titleEn == null || titleEn.trim().isEmpty()) {
            throw new IllegalArgumentException("English title cannot be empty.");
        }
        this.titleEn = titleEn.trim();
    }

    public String getTitleAr() {
        return titleAr;
    }

    public void setTitleAr(String titleAr) {
        if (titleAr == null || titleAr.trim().isEmpty()) {
            throw new IllegalArgumentException("Arabic title cannot be empty.");
        }
        this.titleAr = titleAr.trim();
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        if (genre == null || genre.trim().isEmpty()) {
            throw new IllegalArgumentException("Genre cannot be empty.");
        }
        this.genre = genre.trim();
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        if (durationMinutes <= 0) {
            throw new IllegalArgumentException("Duration must be greater than 0.");
        }
        this.durationMinutes = durationMinutes;
    }

    /**
     * Checks case-insensitively if either the English or Arabic title contains the query.
     * Time Complexity: O(L) where L is the combined title length.
     */
    public boolean matchesTitle(String query) {
        if (query == null || query.trim().isEmpty()) {
            return false;
        }
        String q = query.trim().toLowerCase();
        return titleEn.toLowerCase().contains(q) || titleAr.toLowerCase().contains(q);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s) | Genre: %s | %d min",
                movieId, titleEn, titleAr, genre, durationMinutes);
    }
}
