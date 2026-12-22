package com.bookhub.service;

import com.bookhub.dao.BookDAO;
import com.bookhub.dao.PublisherDAO;
import com.bookhub.model.Publisher;
import com.bookhub.model.Specification;

import java.util.List;

public class PublisherService {
    public static void addPublisher(Publisher publisher) {
        if(publisher == null) {
            throw new IllegalArgumentException("Publisher is null");
        }

        if(publisher.getName() == null || publisher.getName().isBlank()) {
            throw new IllegalArgumentException("Publisher name cannot be empty");
        }

        String phone = publisher.getPhone();

        if(phone != null && !phone.isBlank()) {
            if(!phone.matches("[0-9+() .-]{8,20}")) {
                throw new IllegalArgumentException("Invalid phone number");
            }
        }

        String email = publisher.getEmail();

        if (email != null && !email.isBlank()) {
            if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
                throw new IllegalArgumentException("Invalid email");
            }
        }

        PublisherDAO.insert(publisher);
    }

    public static void updatePublisher(Publisher publisher) {
        if(publisher == null) {
            throw new IllegalArgumentException("Publisher is null");
        }

        if(publisher.getName() == null || publisher.getName().isBlank()) {
            throw new IllegalArgumentException("Publisher name cannot be empty");
        }

        String phone = publisher.getPhone();

        if(phone != null && !phone.isBlank()) {
            if(!phone.matches("[0-9+() .-]{8,20}")) {
                throw new IllegalArgumentException("Invalid phone number");
            }
        }

        String email = publisher.getEmail();

        if (email != null && !email.isBlank()) {
            if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
                throw new IllegalArgumentException("Invalid email");
            }
        }

        Publisher existingPublisher = PublisherDAO.selectById(publisher.getPublisherId());

        if(existingPublisher == null) {
            throw new IllegalArgumentException("Publisher not found");
        }

        PublisherDAO.update(publisher);
    }

    public static void deletePublisher(int publisherId) {
        Publisher publisher = PublisherDAO.selectById(publisherId);

        if(publisher == null) {
            throw new IllegalArgumentException("Publisher not found");
        }

        long count = BookDAO.countBooksByPublisher(publisherId);

        if(count > 0) {
            throw new IllegalArgumentException("Publisher contains book");
        }

        PublisherDAO.delete(publisher);
    }

    public static Publisher getPublisherById(int publisherId) {
        return PublisherDAO.selectById(publisherId);
    }

    public static List<Publisher> getAllPublishers() {
        return PublisherDAO.selectAllPublishers();
    }
}
