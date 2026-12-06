@api @epic=Booking-API
Feature: Booking API
  As a partner system
  I want to manage hotel bookings through the API
  So that guests can book without the website

  # Booking data comes from BookingBuilder: valid, unique and in the future.
  # Only what matters to a scenario is mentioned here.

  Background:
    Given the admin has a valid API token

  @smoke @severity=critical
  Scenario: A booking can be created and read back
    Given a valid booking request
    When the booking is created
    Then the response status is 200
    And the booking can be read back unchanged
    And the booking matches the booking contract

  @regression @severity=normal
  Scenario: A booking can be deleted
    Given an existing booking
    When the booking is deleted with the admin token
    Then the response status is 201
    And the booking no longer exists

  @regression @severity=normal
  Scenario Outline: A booking cannot be <action> with an invalid token
    Given an existing booking
    When the booking is <action> with an invalid token
    Then the response status is 403
    And the booking still exists unchanged

    Examples:
      | action  |
      | updated |
      | deleted |

  @regression @severity=normal
  Scenario Outline: A booking request without <field> is rejected
    Given a valid booking request without <field>
    When the booking is created
    # restful-booker answers 500; a well-designed API would answer 400.
    Then the response status is 500

    Examples:
      | field         |
      | firstname     |
      | booking dates |
