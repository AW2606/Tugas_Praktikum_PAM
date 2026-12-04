package com.example.myprofileapp

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ProfileViewModelTest {

    @Test
    fun dataAwalDariProfilMingguLalu() {
        val s = ProfileViewModel().uiState.value
        assertEquals("Adhitya Warman", s.name)
        assertEquals("+6281234567890", s.phone)
        assertFalse(s.isDarkMode)
        assertFalse(s.isEditing)
    }

    @Test
    fun ubahLaluSimpan() {
        val vm = ProfileViewModel()
        vm.mulaiEdit()
        assertTrue(vm.uiState.value.isEditing)
        vm.ubahNama("Nama Baru")
        vm.ubahLocation("Bandar Lampung")
        vm.simpanEdit()
        assertEquals("Nama Baru", vm.uiState.value.name)
        assertEquals("Bandar Lampung", vm.uiState.value.location)
        assertFalse(vm.uiState.value.isEditing)
    }

    @Test
    fun batalMengembalikanDataLama() {
        val vm = ProfileViewModel()
        vm.mulaiEdit()
        vm.ubahNama("Salah ketik")
        vm.ubahEmail("x@y")
        vm.batalEdit()
        assertEquals("Adhitya Warman", vm.uiState.value.name)
        assertEquals("adhitya.124140007@student.itera.ac.id", vm.uiState.value.email)
        assertFalse(vm.uiState.value.isEditing)
    }

    @Test
    fun toggleDarkMode() {
        val vm = ProfileViewModel()
        vm.toggleDarkMode()
        assertTrue(vm.uiState.value.isDarkMode)
        vm.toggleDarkMode()
        assertFalse(vm.uiState.value.isDarkMode)
    }
}
