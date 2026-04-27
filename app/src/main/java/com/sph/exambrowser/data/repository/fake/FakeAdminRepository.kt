package com.sph.exambrowser.data.repository.fake

import com.sph.exambrowser.data.mock.MockData
import com.sph.exambrowser.domain.model.ActiveStudentSession
import com.sph.exambrowser.domain.model.DashboardSummary
import com.sph.exambrowser.domain.model.ExamCodeConfig
import com.sph.exambrowser.domain.repository.AdminRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

@Singleton
class FakeAdminRepository @Inject constructor() : AdminRepository {
    private val dashboardSummary = MutableStateFlow(MockData.dashboardSummary)
    private val activeSessions = MutableStateFlow(MockData.activeStudentSessions)

    override fun getDashboardSummary(): Flow<DashboardSummary> = dashboardSummary.asStateFlow()

    override fun getActiveStudentSessions(): Flow<List<ActiveStudentSession>> = activeSessions.asStateFlow()

    override suspend fun getExamCodeConfigs(): List<ExamCodeConfig> {
        return MockData.examCodeConfigs.toList()
    }

    override suspend fun updateExamCodeConfig(config: ExamCodeConfig): ExamCodeConfig {
        val current = MockData.examCodeConfigs.indexOfFirst { it.examId == config.examId }
        if (current >= 0) {
            MockData.examCodeConfigs[current] = config
        } else {
            MockData.examCodeConfigs.add(config)
        }
        return config
    }
}
