@ui @epic=Online-shop
Feature: Login
  As a shopper
  I want to log in to the shop
  So that I can buy products

  # No usernames or passwords in this file: "standard", "unknown" and "blank"
  # are resolved by the step code (secrets from .env, random values from builders).

  Background:
    Given the shopper is on the login page

  @smoke @severity=blocker
  Scenario: A standard user logs in and sees the products
    When the shopper logs in as the standard user
    Then the product list is shown

  @regression @severity=normal
  Scenario Outline: Login is refused when the <case>
    When the shopper logs in with a <username> username and a <password> password
    Then the login error says "<message>"

    Examples:
      | case                | username | password | message                            |
      | user is unknown     | unknown  | unknown  | Username and password do not match |
      | username is missing | blank    | standard | Username is required               |
      | password is missing | standard | blank    | Password is required               |

  @regression @severity=normal
  Scenario: A logged-in user can log out
    Given the shopper logs in as the standard user
    When the shopper logs out
    Then the login form is shown
