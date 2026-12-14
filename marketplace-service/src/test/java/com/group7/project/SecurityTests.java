//Group 7 Project - COMP303_001
//NAME: Parineet Kaur
//STUDENT ID: <your number>
//Group Members: Haris Maleji, Sienna Halladeen, Parineet Kaur, Daniel Pagulong
//DATE: 2026-12-13

package com.group7.project;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

// Security tests: starts the app on a random port and checks that
// authentication and role-based authorization work for pages and REST APIs.
// MongoDB must be running (same as when running the app).
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SecurityTests {

	// the random port the test server started on
	@Value("${local.server.port}")
	private int port;

	private WebTestClient client;

	@BeforeEach
	void setUp() {
		client = WebTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
	}

	// ---------- authentication ----------

	// a page without logging in redirects to the login page
	@Test
	void pageWithoutLoginRedirectsToLogin() {
		client.get().uri("/sellers").accept(MediaType.TEXT_HTML)
				.exchange()
				.expectStatus().is3xxRedirection()
				.expectHeader().valueMatches("Location", ".*/login");
	}

	// an API call without credentials is rejected with 401
	@Test
	void apiWithoutLoginIsUnauthorized() {
		client.get().uri("/api/products").accept(MediaType.APPLICATION_JSON)
				.exchange()
				.expectStatus().isUnauthorized();
	}

	// a wrong password is rejected with 401
	@Test
	void wrongPasswordIsUnauthorized() {
		client.get().uri("/api/products").accept(MediaType.APPLICATION_JSON)
				.headers(h -> h.setBasicAuth("admin", "wrongpassword"))
				.exchange()
				.expectStatus().isUnauthorized();
	}

	// the login page itself is public
	@Test
	void loginPageIsPublic() {
		client.get().uri("/login").exchange().expectStatus().isOk();
	}

	// ---------- authorization: REST APIs ----------

	// ADMIN can read the sellers API
	@Test
	void adminCanReadSellersApi() {
		client.get().uri("/api/sellers").accept(MediaType.APPLICATION_JSON)
				.headers(h -> h.setBasicAuth("admin", "admin123"))
				.exchange()
				.expectStatus().isOk();
	}

	// a CUSTOMER cannot delete a seller
	@Test
	void customerCannotDeleteSeller() {
		client.delete().uri("/api/sellers/any-id")
				.headers(h -> h.setBasicAuth("customer", "customer123"))
				.exchange()
				.expectStatus().isForbidden();
	}

	// a CUSTOMER cannot create products
	@Test
	void customerCannotCreateProduct() {
		client.post().uri("/api/products").contentType(MediaType.APPLICATION_JSON)
				.bodyValue("{}")
				.headers(h -> h.setBasicAuth("customer", "customer123"))
				.exchange()
				.expectStatus().isForbidden();
	}

	// a SELLER cannot place orders
	@Test
	void sellerCannotPlaceOrder() {
		client.post().uri("/api/orders").contentType(MediaType.APPLICATION_JSON)
				.bodyValue("{}")
				.headers(h -> h.setBasicAuth("seller", "seller123"))
				.exchange()
				.expectStatus().isForbidden();
	}

	// a CUSTOMER cannot change an order's status
	@Test
	void customerCannotChangeOrderStatus() {
		client.patch().uri("/api/orders/any-id/status").contentType(MediaType.APPLICATION_JSON)
				.bodyValue("{\"status\":\"SHIPPED\"}")
				.headers(h -> h.setBasicAuth("customer", "customer123"))
				.exchange()
				.expectStatus().isForbidden();
	}

	// ---------- authorization: Thymeleaf pages ----------

	// a SELLER cannot open the seller management page
	@Test
	void sellerCannotOpenSellerPages() {
		client.get().uri("/sellers").accept(MediaType.TEXT_HTML)
				.headers(h -> h.setBasicAuth("seller", "seller123"))
				.exchange()
				.expectStatus().isForbidden();
	}

	// a CUSTOMER cannot open the add-product page
	@Test
	void customerCannotOpenAddProductPage() {
		client.get().uri("/products/new").accept(MediaType.TEXT_HTML)
				.headers(h -> h.setBasicAuth("customer", "customer123"))
				.exchange()
				.expectStatus().isForbidden();
	}

	// a SELLER cannot open the order pages
	@Test
	void sellerCannotOpenOrderPages() {
		client.get().uri("/orders").accept(MediaType.TEXT_HTML)
				.headers(h -> h.setBasicAuth("seller", "seller123"))
				.exchange()
				.expectStatus().isForbidden();
	}

	// ADMIN can open the home page
	@Test
	void adminCanOpenHomePage() {
		client.get().uri("/").accept(MediaType.TEXT_HTML)
				.headers(h -> h.setBasicAuth("admin", "admin123"))
				.exchange()
				.expectStatus().isOk();
	}
}
