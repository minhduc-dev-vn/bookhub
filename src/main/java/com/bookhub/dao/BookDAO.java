package com.bookhub.dao;

import com.bookhub.model.Book;
import com.bookhub.model.Category;
import com.bookhub.model.Publisher;
import com.bookhub.util.DBUtil;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.List;

public class BookDAO {
    public static void insert(Book book) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.persist(book);
            trans.commit();
        } catch (Exception e) {
            System.out.println(e);
            trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static void update(Book book) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.merge(book);
            trans.commit();
        } catch (Exception e) {
            System.out.println(e);
            trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static void delete(Book book) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.remove(em.merge(book));
            trans.commit();
        } catch (Exception e) {
            System.out.println(e);
            trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static Book selectById(int bookId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String qString = "select b from Book b " +
                            "left  join fetch b.authors " +
                            "where b.bookId = :bookId";
            TypedQuery<Book> q = em.createQuery(qString, Book.class);
            q.setParameter("bookId", bookId);
            return q.getSingleResult();
        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }

    public static Book selectByIsbn(String isbn) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String qString = "select distinct b from Book b " +
                    "left join fetch b.authors " +
                    "where b.isbn = :isbn";

            TypedQuery<Book> q = em.createQuery(qString, Book.class);
            q.setParameter("isbn", isbn);
            return q.getSingleResult();
        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }

    public static List<Book> selectAllBooks() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();

        try {
            String qString = "select distinct b from Book b " +
                    "left join fetch b.authors " +
                    "order by b.bookId desc";
            TypedQuery<Book> q = em.createQuery(qString, Book.class);
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    //Tìm kiếm và lọc sách

    public static List<Book> searchBooksByTitle(String title) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String qString = "select distinct b from Book b " +
                    "left join fetch b.authors " +
                    "where lower(b.title) like lower(:title)";
            TypedQuery<Book> q = em.createQuery(qString, Book.class);
            q.setParameter("title", "%" + title + "%");
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public static List<Book> selectBooksByCategory(Category category) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String qString = "select distinct b from Book b " +
                    "left join fetch b.authors " +
                    "where b.category = :category";
            TypedQuery<Book> q = em.createQuery(qString, Book.class);
            q.setParameter("category", category);
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public static List<Book> selectBooksByAuthor(int authorId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String qString = "select distinct b from Book b " +
                    "join b.authors a " +
                    "left join fetch b.authors " +
                    "where a.authorId = :authorId";
            TypedQuery<Book> q = em.createQuery(qString, Book.class);
            q.setParameter("authorId", authorId);
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public static List<Book> selectBooksByPublisher(Publisher publisher) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String qString = "select distinct b from Book b " +
                    "left join fetch b.authors " +
                    "where b.publisher = :publisher";
            TypedQuery<Book> q = em.createQuery(qString, Book.class);
            q.setParameter("publisher", publisher);
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public static List<Book> selectBooksByPrice(BigDecimal min, BigDecimal max) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String qString = "select distinct b from Book b " +
                    "left join fetch b.authors " +
                    "where b.price between :min and :max";
            TypedQuery<Book> q = em.createQuery(qString, Book.class);
            q.setParameter("min", min);
            q.setParameter("max", max);
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    //Quản lý tồn kho

    public static List<Book> selectAvailableBooks() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();

        try {
            String qString = "select b from Book b "
                    + "where b.stockQuantity > 0";

            TypedQuery<Book> q = em.createQuery(qString, Book.class);

            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public static List<Book> selectOutOfStockBooks() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();

        try {
            String qString = "select b FROM Book b "
                    + "where b.stockQuantity = 0";

            TypedQuery<Book> q = em.createQuery(qString, Book.class);

            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public static void updateStock(int bookId, int quantity) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();

        try {
            trans.begin();

            String qString = "UPDATE Book b "
                    + "SET b.stockQuantity = b.stockQuantity + :quantity "
                    + "WHERE b.bookId = :bookId "
                    + "AND b.stockQuantity + :quantity >= 0";

            Query q = em.createQuery(qString);
            q.setParameter("quantity", quantity);
            q.setParameter("bookId", bookId);

            int result = q.executeUpdate();

            if (result == 0) {
                throw new IllegalArgumentException(
                        "Book not found or insufficient stock"
                );
            }

            trans.commit();
        } catch (Exception e) {
            System.out.println(e);
            trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    //Các quản lý khác
    public static long countBooksByCategory(int categoryId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();

        try {
            String qString = "select count (b) from Book b "
                    + "where b.category.categoryId = :categoryId";

            TypedQuery<Long> q = em.createQuery(qString, Long.class);
            q.setParameter("categoryId", categoryId);

            return q.getSingleResult();
        } finally {
            em.close();
        }
    }

    public static long countBooksByAuthor(int authorId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();

        try {
            String qString = "select count (distinct b) from Book b "
                    + "join b.authors a "
                    + "where a.authorId = :authorId";

            TypedQuery<Long> q = em.createQuery(qString, Long.class);
            q.setParameter("authorId", authorId);

            return q.getSingleResult();
        } finally {
            em.close();
        }
    }

    public static long countBooksByPublisher(int publisherId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();

        try {
            String qString = "select count (b) FROM Book b "
                    + "where b.publisher.publisherId = :publisherId";

            TypedQuery<Long> q = em.createQuery(qString, Long.class);
            q.setParameter("publisherId", publisherId);

            return q.getSingleResult();
        } finally {
            em.close();
        }
    }
}
