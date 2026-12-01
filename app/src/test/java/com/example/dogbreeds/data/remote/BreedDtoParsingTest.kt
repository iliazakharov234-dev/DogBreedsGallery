package com.example.dogbreeds.data.remote

import com.example.dogbreeds.domain.toEntity
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * The live API returns breed ids as strings (`"id": "1"`), while the rest of
 * the app uses Int. These tests lock the wire format that Moshi codegen sees.
 */
class BreedDtoParsingTest {

    private val moshi = Moshi.Builder().build()
    private val breedListAdapter = moshi.adapter<List<BreedDto>>(
        Types.newParameterizedType(List::class.java, BreedDto::class.java)
    )

    @Test
    fun `parses the current breed response shape`() {
        val json = """
            [
              {
                "id": "1",
                "name": "Affenpinscher",
                "life_span": "12-15",
                "temperament": "Confident, alert",
                "origin": "Germany",
                "description": "Small, sturdy toy breed.",
                "bred_for": null,
                "reference_image_id": "0LJiOVlxp",
                "image": {
                  "id": "0LJiOVlxp",
                  "url": "https://cdn2.thedogapi.com/images/0LJiOVlxp.jpg",
                  "width": 2048,
                  "height": 1880
                }
              }
            ]
        """.trimIndent()

        val breed = breedListAdapter.fromJson(json)!!.single()

        assertEquals("1", breed.id)
        assertEquals("Affenpinscher", breed.name)
        assertEquals("12-15", breed.lifeSpan)
        assertEquals("Small, sturdy toy breed.", breed.description)
        assertNull(breed.bredFor)
        assertEquals(
            "https://cdn2.thedogapi.com/images/0LJiOVlxp.jpg",
            breed.image?.url
        )

        val entity = breed.toEntity()!!
        assertEquals(1, entity.id)
        assertEquals("Small, sturdy toy breed.", entity.description)
        assertEquals("12-15", entity.lifeSpan)
        assertEquals(false, entity.isFavorite)
    }

    @Test
    fun `falls back to bred_for when description is absent`() {
        val json = """
            {
              "id": "2",
              "name": "Afghan Hound",
              "bred_for": "Hunting"
            }
        """.trimIndent()

        val breed = moshi.adapter(BreedDto::class.java).fromJson(json)!!
        val entity = breed.toEntity()!!

        assertEquals(2, entity.id)
        assertEquals("Hunting", entity.description)
        assertEquals("—", entity.lifeSpan)
    }

    @Test
    fun `ignores a non numeric breed id instead of crashing`() {
        val json = """{"id":"not-a-number","name":"Unknown"}"""

        val breed = moshi.adapter(BreedDto::class.java).fromJson(json)!!

        assertNull(breed.toEntity())
    }

    @Test
    fun `parses an image search response`() {
        val json = """
            [
              {
                "id": "BJa4kxc4X",
                "url": "https://cdn2.thedogapi.com/images/BJa4kxc4X_1280.jpg",
                "width": 1600,
                "height": 1199
              }
            ]
        """.trimIndent()

        val image = moshi.adapter<List<ImageDto>>(
            Types.newParameterizedType(List::class.java, ImageDto::class.java)
        ).fromJson(json)!!.single()

        assertEquals("BJa4kxc4X", image.id)
        assertEquals(1600, image.width)
    }
}
