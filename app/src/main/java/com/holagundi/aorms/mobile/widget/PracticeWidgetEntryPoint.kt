package com.holagundi.aorms.mobile.widget

import com.holagundi.aorms.mobile.data.local.ProjectDao
import com.holagundi.aorms.mobile.data.local.SuiteDao
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface PracticeWidgetEntryPoint {
    fun suiteDao(): SuiteDao
    fun projectDao(): ProjectDao
}
