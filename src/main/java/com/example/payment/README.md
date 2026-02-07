## Refactoring notes – PaymentProcessor

The original PaymentProcessor class was hard to unit test because it was tightly
coupled to several external systems. It directly called a payment API, wrote to
the database, and sent confirmation emails. It also used static calls and a
hardcoded API key.

Because of this, it was not possible to test the PaymentProcessor in isolation
without having real implementations of the external services.

To solve this, the external dependencies were extracted into interfaces
(PaymentGateway, PaymentRepository and EmailSender). The result from the payment
call is also represented as an interface (PaymentResponse) so the success/fail
scenario can be controlled in tests. These dependencies are now provided to the
PaymentProcessoor through constructor injection.

This refactoring makes the class easier to test and follows the dependency
inversion principle. The PaymentProcessor can now be unit tested using mocked
dependencies, without relying on real payment services, databases or email
systems.