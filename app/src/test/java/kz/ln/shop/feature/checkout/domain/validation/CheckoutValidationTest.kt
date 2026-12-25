package kz.ln.shop.feature.checkout.domain.validation

import org.junit.Assert
import org.junit.Test

class CheckoutValidationTest {

    @Test
    fun `empty name is rejected`() {
        Assert.assertNotNull(CheckoutValidation.validateName(""))
    }

    @Test
    fun `name with digits is rejected`() {
        Assert.assertNotNull(CheckoutValidation.validateName("Иван2"))
    }

    @Test
    fun `valid name passes`() {
        Assert.assertNull(CheckoutValidation.validateName("Иван Петров"))
    }

    @Test
    fun `phone with letters is rejected`() {
        Assert.assertNotNull(CheckoutValidation.validatePhone("+7 abc 123 45 67"))
    }

    @Test
    fun `too short phone is rejected`() {
        Assert.assertNotNull(CheckoutValidation.validatePhone("123"))
    }

    @Test
    fun `formatted phone passes`() {
        Assert.assertNull(CheckoutValidation.validatePhone("+7 (701) 123-45-67"))
    }

    @Test
    fun `short address is rejected`() {
        Assert.assertNotNull(CheckoutValidation.validateAddress("ул 1"))
    }
}