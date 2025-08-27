package com.example.functions.product.functions;

import com.example.functions.product.dto.Requests.IdRequest;
import com.example.functions.product.model.Product;
import com.example.functions.product.repo.ProductRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

@Configuration
public class ProductFunctions {

  private final ProductRepository repo;

  public ProductFunctions(ProductRepository repo) { this.repo = repo; }

  @Bean
  public Supplier<List<Product>> listProducts() {
    return () -> repo.findAll();
  }

  @Bean
  public Function<IdRequest, Product> getProductById() {
    return (req) -> {
      if (req == null || req.id == null) throw new IllegalArgumentException("id requerido");
      Optional<Product> p = repo.findById(req.id);
      return p.orElse(null);
    };
  }

  @Bean
  public Function<Product, Product> createProduct() {
    return (p) -> {
      if (p == null) throw new IllegalArgumentException("body requerido");
      if (p.sku == null || p.sku.isBlank()) throw new IllegalArgumentException("sku requerido");
      if (p.nombre == null || p.nombre.isBlank()) throw new IllegalArgumentException("nombre requerido");
      if (p.stock == null) p.stock = 0;
      return repo.insert(p);
    };
  }

  @Bean
  public Function<Product, Product> updateProduct() {
    return (p) -> {
      if (p == null || p.id == null) throw new IllegalArgumentException("id requerido");
      return repo.update(p);
    };
  }

  @Bean
  public Function<IdRequest, Void> deleteProduct() {
    return (req) -> {
      if (req == null || req.id == null) throw new IllegalArgumentException("id requerido");
      repo.deleteById(req.id);
      return null;
    };
  }
}
