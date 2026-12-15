package com.serdo.product_api.repository;

import com.serdo.product_api.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("select o from Order o left join fetch o.user left join fetch o.items i left join fetch i.product where o.id = :id")
    Optional<Order> findByIdWithItems(@Param("id") Long id);

    @Query("select o from Order o left join fetch o.user left join fetch o.items i left join fetch i.product")
    List<Order> findAllWithItems();

    @Query("select o from Order o join fetch o.user u left join fetch o.items i left join fetch i.product where u.username = :username")
    List<Order> findAllByUsernameWithItems(@Param("username") String username);

    @Query("select count(i) > 0 from OrderItem i where i.product.id = :productId")
    boolean existsItemWithProduct(@Param("productId") Long productId);
}
