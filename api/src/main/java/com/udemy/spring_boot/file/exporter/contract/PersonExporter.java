package com.udemy.spring_boot.file.exporter.contract;

import com.udemy.spring_boot.data.dto.PersonDTO;
import org.springframework.core.io.Resource;

import java.util.List;

public interface PersonExporter {

    Resource exportPeople(List<PersonDTO> people) throws Exception;

    Resource exportPerson(PersonDTO person) throws Exception;
}
