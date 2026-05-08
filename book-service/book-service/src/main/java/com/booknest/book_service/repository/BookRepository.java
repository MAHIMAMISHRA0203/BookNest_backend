package com.booknest.book_service.repository;

import com.booknest.book_service.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    List<Book> findByTitleContainingIgnoreCase(String title);

    List<Book> findByAuthorContainingIgnoreCase(String author);

    @Query(value = "SELECT * FROM books b " +
            "WHERE b.active = true AND " +
            "CONCAT(',', LOWER(REPLACE(b.genre, ' ', '')), ',') " +
            "LIKE CONCAT('%,', LOWER(REPLACE(:genre, ' ', '')), ',%')",
            nativeQuery = true)
    List<Book> findByGenreToken(@Param("genre") String genre);

    Optional<Book> findByIsbn(String isbn);

    List<Book> findByPriceBetween(Double minPrice, Double maxPrice);

    List<Book> findByStockGreaterThan(Integer stock);

    List<Book> findByFeaturedTrue();

    List<Book> findByActiveTrue();

    @Query("SELECT b FROM Book b WHERE b.stock = 0 AND b.active = true")
    List<Book> findOutOfStockBooks();

    @Query("SELECT b FROM Book b WHERE b.stock <= :threshold AND b.active = true")
    List<Book> findLowStockBooks(@Param("threshold") Integer threshold);

    @Query("SELECT b FROM Book b WHERE " +
            "LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(b.author) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(b.genre) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(b.isbn) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(b.publisher) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Book> searchByKeyword(@Param("keyword") String keyword);

    @Query("SELECT b FROM Book b WHERE b.active = true ORDER BY b.createdAt DESC")
    List<Book> findNewArrivals();

    @Query("SELECT b FROM Book b WHERE b.active = true ORDER BY b.rating DESC")
    List<Book> findTopRated();
}
