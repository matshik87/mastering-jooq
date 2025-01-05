package org.packt.jooq.api

import org.packt.jooq.model.office.*
import org.packt.jooq.model.schema.tables.pojos.Employee
import org.packt.jooq.model.schema.tables.pojos.Office
import org.packt.jooq.repository.office.OfficeRepository
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/offices")
class OfficeController(val repository: OfficeRepository) {
    @GetMapping
    fun getAllOffices(): ResponseEntity<List<OfficeEntity>> {
        return ResponseEntity.ok(repository.findAllOfficeEntities());
    }

    @GetMapping(value = ["/territory/{territory}"])
    fun getOfficeByTerritory(@PathVariable territory: String): ResponseEntity<List<OfficeEntity>> {
        return ResponseEntity.ok(repository.findOfficesInTerritory(territory));
    }

    @GetMapping(value = ["/cities"])
    fun getOfficeWithCity(): ResponseEntity<List<Office>> {
        return ResponseEntity.ok(repository.getOfficeWithCity());
    }

    @GetMapping(value = ["/cities/{pattern}"])
    fun getOfficeWithCity(@PathVariable pattern: String): ResponseEntity<List<Office>> {
        return ResponseEntity.ok(repository.getOfficesMatchingPattern(pattern));
    }

    @GetMapping("/distinct")
    fun getDistinctOffices(): ResponseEntity<List<Office>> {
        return ResponseEntity.ok(repository.getDistinctOffices())
    }

    @PostMapping
    fun addOffice(@RequestBody newOffice: OfficeEntity): ResponseEntity<Office?> {
        return ResponseEntity.ok(repository.createOffice(newOffice))
    }

    @PutMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    fun updateCityAndCountry(@RequestBody updateRequest: UpdateOffice): Unit {
        repository.updateCityAndCountry(updateRequest)
    }

    @DeleteMapping("/{officeCode}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun removeOffice(@PathVariable officeCode: String): Unit {
        repository.removeOffice(officeCode)
    }

    @GetMapping(value = ["/data"])
    fun getAllOfficeData(): ResponseEntity<List<OfficeData>> {
        return ResponseEntity.ok(repository.getAllOfficeDetails());
    }

    @PostMapping("/new")
    @ResponseStatus(HttpStatus.OK)
    fun createOffice(@RequestBody newOffice: OfficeEntity): Office {
        return repository.createNewOffice(newOffice)
    }

    @PutMapping("/change")
    @ResponseStatus(HttpStatus.OK)
    fun updateOffice(@RequestBody newOffice: OfficeEntity): Office {
        return repository.updateExistingOffice(newOffice)
    }

    @GetMapping("/page-by-density/{min}/{max}")
    @ResponseStatus(HttpStatus.OK)
    fun retrieveByDensity(@PathVariable min: Int, @PathVariable max: Int): Map<Office, List<Employee>> {
        return repository.getOfficesByEmployeeDensity(min, max)
    }

    //TODO: a commercial feature;/
    @GetMapping("/page-by-density2/{min}/{max}")
    @ResponseStatus(HttpStatus.OK)
    fun retrieveByDensity2(@PathVariable min: Int, @PathVariable max: Int): Map<Office, List<Employee>> {
        return repository.getOfficesByEmployeeDensityUsingQualifier(min, max)
    }

    @GetMapping("/tmp")
    fun getTmpOffice(): List<OfficeTmp> = repository.funTriesWithOffice()

    @GetMapping("/nextSalary")
    fun getNextSalary(): List<SalaryByOffice> = repository.getSalariesByOffice()

    @GetMapping("averageSalary")
    fun getAverageSalaryPerOffice(): List<OfficeSalaryDetails> = repository.getDetailedOfficeInfo()
}