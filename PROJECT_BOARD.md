# PokeMart Capstone Project Board

Kanban plan for the `pokemart-api` capstone. Each card is scoped to one focused coding or Insomnia session.

## Backlog

### API

- Implement `GET /categories`.
- Implement `GET /categories/{id}` with not-found handling.
- Implement `GET /categories/{id}/products`.
- Implement `POST /categories` for administrators.
- Implement `PUT /categories/{id}` for administrators.
- Implement `DELETE /categories/{id}` for administrators.
- Verify category endpoints return the required JSON shape and status codes.
- Fix product search behavior for name-only searches.
- Fix product filtering behavior for category-only searches.
- Fix product filtering behavior for price ranges.
- Verify combined product search and filter criteria.

### Database

- Run the video game store database script in MySQL Workbench.
- Verify the selected database contains categories, products, and demo users.
- Confirm the API connection points to the PokeMart database.
- Add any approved custom PokeMart products through the database or API.

### Frontend

- Configure the web app to use the local PokeMart API.
- Run the web app and verify products load by category.
- Verify the category and product browsing flow after API changes.
- Verify the cart and checkout flow still works with the updated API.

### Tests

- Add service tests for listing categories.
- Add service tests for finding a category by ID.
- Add service tests for creating, updating, and deleting categories.
- Add tests for missing-category behavior.
- Add unit tests covering product search and filter bugs.
- Create Insomnia requests for registration and login.
- Create Insomnia requests for all category endpoints.
- Create Insomnia requests for product search and filter combinations.

## Todo

### API

- Review the existing controller, service, repository, and model layers.
- Review authentication and role-protection patterns before implementing admin routes.

### Database

- Confirm the video game store SQL script is the one selected for PokeMart.

### Frontend

- Identify the frontend API base URL and the main product/category screens.

### Tests

- Reproduce each starter search/filter bug before making fixes.

## In Progress

### API

- No cards currently assigned.

### Database

- No cards currently assigned.

### Frontend

- No cards currently assigned.

### Tests

- No cards currently assigned.

## Done

### API

- No cards currently completed.

### Database

- No cards currently completed.

### Frontend

- No cards currently completed.

### Tests

- No cards currently completed.

