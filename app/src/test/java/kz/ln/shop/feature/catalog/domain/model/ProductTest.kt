package kz.ln.shop.feature.catalog.domain.model

import org.junit.Assert
import org.junit.Test

class ProductTest {

    private fun product(price: Double, discount: Double) = Product(
        id = 1, title = "t", description = "", price = price,
        discountPercent = discount, category = "c", brand = null,
        rating = 4.0, thumbnailUrl = "", imageUrls = emptyList(), isInStock = true
    )

    @Test
    fun `discounted price is rounded to two decimals`() {
        Assert.assertEquals(8.94, product(9.99, 10.48).discountedPrice, 0.001)
    }

    @Test
    fun `no discount keeps the price`() {
        val p = product(10.0, 0.0)
        Assert.assertEquals(10.0, p.discountedPrice, 0.001)
        Assert.assertFalse(p.hasDiscount)
    }

    @Test
    fun `positive discount is reported`() {
        Assert.assertTrue(product(10.0, 5.0).hasDiscount)
    }
}