package com.example.adurepets

import com.example.adurepets.enums.RequestStatus
import com.example.adurepets.models.BasketItemResponse
import com.example.adurepets.models.Inquire
import com.example.adurepets.models.LikedPetResponse
import com.example.adurepets.models.Order
import com.example.adurepets.models.OrderItem
import com.example.adurepets.models.PaymentResponse
import com.example.adurepets.models.Pet
import com.example.adurepets.models.PetImage
import com.example.adurepets.models.PetListResponse
import com.example.adurepets.models.PetProduct
import com.example.adurepets.models.PetProductImage
import com.example.adurepets.models.PetProductListResponse
import com.example.adurepets.models.PetShop
import com.example.adurepets.models.Seller
import com.example.adurepets.models.SellerDashboardData
import com.example.adurepets.models.SellerOrderItem
import com.example.adurepets.models.SellerRegisterRequest
import com.example.adurepets.models.TokenResponse
import com.example.adurepets.models.User
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @POST("register")
    suspend fun register(@Body user: User): Response<ResponseBody>

    @POST("login")
    suspend fun login(@Body userInfo: MutableMap<String, String>): Response<ResponseBody>

    @GET("test-token")
    suspend fun testToken(): Response<TokenResponse>

    @GET("pets")
    suspend fun getPets(
        @Query("page") page: Int = 1,
        @Query("searchQ") searchQ: String? = null,
        @Query("listType") listType: String? = null,
        @Query("slAnimalType") slAnimalType: List<String>? = null,
        @Query("min") min: Double? = null,
        @Query("max") max: Double? = null
    ): Response<PetListResponse>


    @GET("petProducts")
    suspend fun getPetProducts(
        @Query("page") page: Int = 1,
        @Query("searchQ") searchQ: String? = null,
        @Query("petSupplyType") petSupplyType: List<String>? = null,
        @Query("slAnimalType") slAnimalType: List<String>? = null,
    ): Response<PetProductListResponse>

    @GET("/pets/seller")
    suspend fun getSellersPets(): Response<List<Pet>>

    @GET("/user/recommendation")
    suspend fun getUserRecommendation(): Response<List<Pet>>

    @GET("/username")
    suspend fun getUsersName(): Response<ResponseBody>

    @GET("/userProfile")
    suspend fun getUserProfile(): Response<User>

    @PATCH("/updateUserInfo")
    suspend fun updateUserInfo(@Body updateColumn: MutableMap<String, String>): Response<ResponseBody>

    @POST("pets")
    suspend fun newPet(@Body pet: Pet): Response<ResponseBody>

    @PATCH("/pets/{id}")
    suspend fun updatePet(@Path("id") id: Int, @Body petUpdateColumn: Pet): Response<ResponseBody>

    @DELETE("pets/{petId}/petImages/{petImageId}")
    suspend fun deletePetImage(@Path("petId") petId: Int, @Path("petImageId") petImageId: Int): Response<ResponseBody>

    @GET("likedPets")
    suspend fun getBasketItem(): Response<Map<Double, List<LikedPetResponse>>>

    @POST("likedPets/{petId}")
    suspend fun newLikedPet(@Path("petId") petId: Int?): Response<ResponseBody>


    @DELETE("/likedPets/{id}")
    suspend fun unLikedPet(@Path("id") id: Int): Response<ResponseBody>

    @GET("basket")
    suspend fun getUserBasketItems(): Response<Map<Double, List<BasketItemResponse>>>

    @POST("basket/{petProductId}")
    suspend fun addUserBasketItem(@Path("petProductId") petProductId: Int, @Body quantity: Map<String, Int>): Response<ResponseBody>

    @DELETE("basket/{id}")
    suspend fun removeUserBasketItem(@Path("id") id: Int?): Response<ResponseBody>

    @PATCH("basket/{id}")
    suspend fun updateBasketItemQuantity(@Path("id") id: Int?, @Body quantity: Map<String, Int>): Response<ResponseBody>

    @GET("orders")
    suspend fun getUserOrders(): Response<List<Order>>

    @GET("orders/{orderId}")
    suspend fun getPetsByOrder(@Path("orderId") orderId: Int?): Response<List<OrderItem>>

    @GET("orders/seller/customerOrders")
    suspend fun getSellerUserOrderHistory(): Response<List<SellerOrderItem>>

    @PATCH("orders/seller/{orderItemId}")
    suspend fun updateSellersUserOrder(@Path("orderItemId") orderItemId: Int,@Body requestStatus: RequestStatus): Response<ResponseBody>

    @POST("orders")
    suspend fun placeOrder(): Response<Int?>

    @GET("pets/{id}")
    suspend fun getOnePet(@Path("id") petId: Int): Response<Pet>

    @GET("/pets/seller/{id}")
    suspend fun getOneSellerPet(@Path("id") petId: Int): Response<Pet>

    @GET("petImages/{petId}")
    suspend fun getImagePet(@Path("petId") petId: Int): Response<List<PetImage>>

    @Multipart
    @POST("petImages/{petId}")
    suspend fun uploadFile(@Path("petId") petId: Int, @Part() imageFiles: List<MultipartBody.Part>): Response<ResponseBody>

    @POST("payment/create")
    suspend fun createPayment(@Query("orderId") orderId: Int): Response<PaymentResponse>

    @GET("petProducts/{petProductId}")
    suspend fun getOnePetProduct(@Path("petProductId") petProductId: Int): Response<PetProduct>

    @GET("petProductsImages/{petProductId}")
    suspend fun getPetProductImage(@Path("petProductId") petProductId: Int): Response<List<PetProductImage>>

    @DELETE("petProducts/{petProductId}/petProductImages/{petProductImageId}")
    suspend fun deletePetProductImage(@Path("petProductId") petProductId: Int, @Path("petProductImageId") petProductImageId: Int): Response<ResponseBody>

    @DELETE("petProducts/{petProductId}")
    suspend fun deleteOnePetProduct(@Path("petProductId") petProductId: Int): Response<ResponseBody>

    @POST("seller/login")
    suspend fun sellerLogin(@Body credential: Map<String, String>): Response<ResponseBody>

    @POST("seller/register")
    suspend fun sellerRegister(@Body request: SellerRegisterRequest): Response<ResponseBody>

    @GET("sellerProfile")
    suspend fun getSellerProfile(): Response<Seller>

    @PATCH("updateSellerInfo")
    suspend fun updateSellerInfo(@Body updateColumn: MutableMap<String, String>): Response<ResponseBody>

    @GET("seller/dhbData")
    suspend fun sellerDhbData(): Response<SellerDashboardData>

    @POST("petProducts")
    suspend fun createNewPetProduct(@Body petProduct: PetProduct): Response<ResponseBody>

    @Multipart
    @POST("petProductImages/{petProductId}")
    suspend fun uploadFileProduct(@Path("petProductId") petId: Int, @Part() imageFiles: List<MultipartBody.Part>): Response<ResponseBody>

    @GET("sellersPetProducts")
    suspend fun sellersPetProducts(): Response<List<PetProduct>>

    @PATCH("petProducts/{petProductId}")
    suspend fun sellerUpdatePetProduct(@Path("petProductId") petProductId: Int, @Body petProduct: PetProduct): Response<ResponseBody>

    @GET("checkUserProfile")
    suspend fun checkUserProfile(): Response<ResponseBody>

    @GET("inquires/sellerInquires")
    suspend fun getSellerInquires(): Response<List<Inquire>>

    @POST("inquires/userCreateInquires/{petId}")
    suspend fun userCreateInquires(@Path("petId") petId: Int): Response<ResponseBody>

    @GET("seller/shop")
    suspend fun getSellerShop(): Response<PetShop>

    @PATCH("seller/updateShop")
    suspend fun updateSellerShop(@Body updateColumn: MutableMap<String, String>): Response<ResponseBody>

    @GET("shop/{petShopId}")
    suspend fun getShopInfo(@Path("petShopId") petShopId: Int): Response<PetShop>

    @GET("/shop/petProducts/{petShopId}")
    suspend fun getShopPetProducts(@Path("petShopId") petShopId: Int): Response<List<PetProduct>>

    @GET("/shop/pets/{petShopId}")
    suspend fun getShopPets(@Path("petShopId") petShopId: Int): Response<List<Pet>>

    @DELETE("pets/{id}")
    suspend fun deletePet(@Path("id") id: Int): Response<ResponseBody>

    @GET("pets/{sellerId}/sellerContact")
    suspend fun getSellerContact(@Path("sellerId") sellerId: Int): Response<Seller>
}