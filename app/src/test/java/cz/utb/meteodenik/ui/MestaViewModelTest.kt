package cz.utb.meteodenik.ui

import org.junit.Assert.*
import org.junit.Test

class MestaViewModelTest {
    @Test fun pridaniTrimovaniADuplikat() {
        val vm = MestaViewModel()
        val puvodni = vm.stav.value
        assertFalse(vm.pridatMesto("   "))
        assertEquals(puvodni, vm.stav.value)
        assertTrue(vm.pridatMesto("  Praha  "))
        assertEquals("Praha", vm.stav.value.mesta.last().nazev)
        assertEquals(3, puvodni.mesta.size)
        assertFalse(vm.pridatMesto("pRaHa"))
        assertEquals(4, vm.stav.value.mesta.size)
        assertTrue(vm.stav.value.jeDuplikat)
        vm.zrusitChybu()
        assertFalse(vm.stav.value.jeDuplikat)
    }

    @Test fun smazaniANoveId() {
        val vm = MestaViewModel()
        vm.pridatMesto("Praha")
        val id = vm.stav.value.mesta.last().id
        vm.smazatMesto(id)
        vm.pridatMesto("Plzeň")
        assertTrue(vm.stav.value.mesta.last().id > id)
        assertFalse(vm.stav.value.mesta.any { it.id == id })
    }
}
