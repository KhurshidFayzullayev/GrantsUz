package com.example.grantsuz.data.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.grantsuz.data.model.Grant
import com.google.firebase.database.DatabaseReference
import kotlinx.coroutines.tasks.await

class GrantPagingSource(
    private val grantsRef: DatabaseReference,
    private val category: String = "all",
    private val searchQuery: String = ""
) : PagingSource<String, Grant>() {

    override fun getRefreshKey(state: PagingState<String, Grant>): String? = null

    override suspend fun load(params: LoadParams<String>): LoadResult<String, Grant> {
        return try {
            val pageSize = params.loadSize.toLong()

            val query = if (params.key != null) {
                grantsRef.orderByKey().startAfter(params.key).limitToFirst(pageSize.toInt())
            } else {
                grantsRef.orderByKey().limitToFirst(pageSize.toInt())
            }

            val snapshot = query.get().await()
            val grants = snapshot.children
                .mapNotNull { it.getValue(Grant::class.java) }
                .filter { grant ->
                    val matchesCategory = category == "all" || grant.category == category
                    val matchesSearch = searchQuery.isBlank() ||
                            grant.title.contains(searchQuery, ignoreCase = true) ||
                            grant.organization.contains(searchQuery, ignoreCase = true) ||
                            grant.country.contains(searchQuery, ignoreCase = true)
                    matchesCategory && matchesSearch
                }

            val nextKey = if (grants.size < pageSize) null
            else snapshot.children.lastOrNull()?.key

            LoadResult.Page(
                data = grants,
                prevKey = null,
                nextKey = nextKey
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}