package com.example.adurepets.adapters
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.example.adurepets.R
import com.example.adurepets.fragments.fg_main.ShoppingFragment
import com.example.adurepets.interfaces.OrderIdListener
import com.example.adurepets.interfaces.PetItemIdListener
import com.example.adurepets.models.Order
import com.example.adurepets.models.OrderItem

class OrderListHolder(itemView: View): RecyclerView.ViewHolder(itemView) {
    val recyclerView: RecyclerView = itemView.findViewById(R.id.orderList)

    var userOrdersAdapter: UserOrdersAdapter? = null
}

class OrderPageAdapter(private val orderList: List<Order>, private val onClickShowOrdItem: OrderIdListener): RecyclerView.Adapter<OrderListHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): OrderListHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_fragment_recycle_view_orderlist, parent, false)

        return OrderListHolder(view)    }

    override fun onBindViewHolder(holder: OrderListHolder, position: Int) {

        val pendingOrders = orderList.filter { it.status == "PENDING" }
        val completedOrders = orderList.filter { it.status == "COMPLETED" }
        val cancelledOrders = orderList.filter { it.status == "CANCELLED" }

        val filtered = when (position) {
            0 -> pendingOrders
            1 -> completedOrders
            2 -> cancelledOrders
            else -> emptyList()
        }

        holder.userOrdersAdapter = UserOrdersAdapter(filtered, onClickShowOrdItem)
        holder.recyclerView.adapter = holder.userOrdersAdapter

    }

    override fun getItemCount(): Int = 3

    fun updateFromOrderItemList(context: Context, orderItemList: List<OrderItem>, orderId: Int, recyclerView: RecyclerView) {
        val adapter: UserOrdersAdapter? = recyclerView.adapter as? UserOrdersAdapter

        if (adapter == null) return

        adapter.updateOrderItemList(context, orderItemList, orderId, recyclerView)
    }

    fun startLoadingFromOrderList( orderId: Int, recyclerView: RecyclerView) {
        val adapter: UserOrdersAdapter? = recyclerView.adapter as? UserOrdersAdapter

        if (adapter == null) return

        adapter.startLoadingOrderItemList(orderId, recyclerView)
    }

    fun endLoadingFromOrderList(orderId: Int, recyclerView: RecyclerView) {
        val adapter: UserOrdersAdapter? = recyclerView.adapter as? UserOrdersAdapter

        if (adapter == null) return

        adapter.stopLoadingOrderItemList(orderId, recyclerView)
    }

    fun closeFromOrderItemList(orderId: Int, recyclerView: RecyclerView) {
        val adapter: UserOrdersAdapter? = recyclerView.adapter as? UserOrdersAdapter

        if (adapter == null) return

        adapter.closeOrderItemList( orderId, recyclerView)
    }

    fun getCurrentPage(currentPagePos: Int, layoutManager: LinearLayoutManager): RecyclerView? {
        return layoutManager.findViewByPosition(currentPagePos) as? RecyclerView
    }
}