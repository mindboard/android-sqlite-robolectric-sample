@file:Suppress("InvalidPackageDeclaration")
package com.example.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.Before
import org.junit.After
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class MyDataTest {
    private var myData: MyData? = null

    @Before
    fun setup() {
        val context: Context  = ApplicationProvider.getApplicationContext()
        myData = MyData(context)
    }

    @After
    fun teardown() {
        myData?.close()
    }

    @Test fun test1() = runTest {
        myData!!.addUser("foo")
        val users = myData!!.getUsers()
        assertThat(users).hasSize(1)
        assertThat(users.firstOrNull()?.name=="foo").isTrue()
    }

    @Test fun test2() = runTest {
        myData!!.addUser("foo")
        val users1 = myData!!.getUsers()
        assertThat(users1).hasSize(1)
        assertThat(users1?.firstOrNull()?.name=="foo").isTrue()

        myData!!.addUser("bar")
        val users2 = myData!!.getUsers()
        assertThat(users2).hasSize(2)
        assertThat(users2.firstOrNull()?.name=="foo").isTrue()
        assertThat(users2.drop(1).firstOrNull()?.name=="bar").isTrue()
    }
}
