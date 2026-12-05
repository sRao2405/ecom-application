package com.ecom.application.Repository;

import com.ecom.application.Model.CartItem;
import com.ecom.application.Model.Product;
import com.ecom.application.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    CartItem findByUserAndProduct(User user, Product product);

    void deleteByUserAndProduct(User user, Product product);

}
