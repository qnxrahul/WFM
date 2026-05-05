package com.wfm.app.data.local.dao

import androidx.room.*
import com.wfm.app.data.local.entity.HierarchyNodeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HierarchyDao {
    @Query("SELECT * FROM hierarchy_nodes WHERE level = :level ORDER BY name")
    fun getNodesByLevel(level: String): Flow<List<HierarchyNodeEntity>>

    @Query("SELECT * FROM hierarchy_nodes WHERE parentId = :parentId ORDER BY name")
    fun getChildNodes(parentId: String): Flow<List<HierarchyNodeEntity>>

    @Query("SELECT * FROM hierarchy_nodes WHERE id = :id")
    suspend fun getNode(id: String): HierarchyNodeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNodes(nodes: List<HierarchyNodeEntity>)

    @Query("DELETE FROM hierarchy_nodes")
    suspend fun clearAll()

    @Query("SELECT * FROM hierarchy_nodes WHERE level = 'ZONE'")
    fun getZones(): Flow<List<HierarchyNodeEntity>>

    @Query("SELECT * FROM hierarchy_nodes WHERE level = 'CIRCLE' AND parentId = :zoneId")
    fun getCircles(zoneId: String): Flow<List<HierarchyNodeEntity>>

    @Query("SELECT * FROM hierarchy_nodes WHERE level = 'DIVISION' AND parentId = :circleId")
    fun getDivisions(circleId: String): Flow<List<HierarchyNodeEntity>>

    @Query("SELECT * FROM hierarchy_nodes WHERE level = 'SECTION' AND parentId = :subdivisionId")
    fun getSections(subdivisionId: String): Flow<List<HierarchyNodeEntity>>
}
