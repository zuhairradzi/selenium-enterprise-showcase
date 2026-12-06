@ui @epic=Online-shop
Feature: Shopping cart
  As a logged-in shopper
  I want to collect products in a cart
  So that I can buy them together

  Background:
    Given the shopper is logged in as the standard user

  @smoke @severity=critical
  Scenario: Added products appear on the badge and in the cart
    When the shopper adds these products to the cart:
      | Sauce Labs Backpack   |
      | Sauce Labs Bike Light |
    Then the cart badge shows 2
    And the cart contains exactly the added products

  @regression @severity=normal
  Scenario Outline: The cart badge counts <count> products
    When the shopper adds <count> different products to the cart
    Then the cart badge shows <count>

    Examples:
      | count |
      | 1     |
      | 3     |
      | 6     |

  @regression @severity=normal
  Scenario: Removing a product from the cart updates the badge
    Given the shopper adds these products to the cart:
      | Sauce Labs Backpack   |
      | Sauce Labs Bike Light |
    When the shopper removes "Sauce Labs Backpack" from the cart
    Then the cart contains only "Sauce Labs Bike Light"
    And the cart badge shows 1
