package com.example.crud.service;

import com.example.crud.domain.address.Address;
import com.example.crud.domain.product.Product;
import com.example.crud.domain.product.ProductRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AddressSearch {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final ProductRepository productRepository;

    public AddressSearch(RestTemplate restTemplate, ObjectMapper objectMapper, ProductRepository productRepository) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
        this.productRepository = productRepository;
    }

    public String searchAddress(String cep) {
        String url = "https://viacep.com.br/ws/{cep}/json/";

        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class, cep);

        try {
            Address address = objectMapper.readValue(response.getBody(), Address.class);
            return address.getLocalidade();
        } catch (JsonProcessingException e) {
            e.printStackTrace();
            return null;
        }
    } // esse metodo pega a cidade referente ao cep informado

    public Boolean CepCityIsInProduct(String cep, String id) {
                String city = searchAddress(cep);
        if (city == null){
            return false;
        }

        Product product = productRepository.findById(id).orElse(null);
        if(product == null){
            return false;
        }
        return city.equalsIgnoreCase(product.getDistribution_center());
    } // aqui compara a cidade do primeiro metodo com a cidade do distribution_center do produto inromado pelo ID
}
