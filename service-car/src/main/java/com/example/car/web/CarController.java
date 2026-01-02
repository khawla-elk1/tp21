package com.example.car.web;

import com.example.car.entities.Car;
import com.example.car.repositories.CarRepository;
import com.example.car.services.ClientApi;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cars")
public class CarController {

    private final CarRepository repo;
    private final ClientApi clientApi;

    public CarController(CarRepository repo, ClientApi clientApi) {
        this.repo = repo;
        this.clientApi = clientApi;
    }

    @PostMapping
    public Car save(@RequestBody Car car) {
        // Sauvegarde uniquement la voiture (DB locale carservicedb)
        return repo.save(car);
    }

    @GetMapping
    public List<Car> findAll() {
        List<Car> cars = repo.findAll();

        // Enrichissement : pour chaque voiture, récupérer le client
        for (Car car : cars) {
            if (car.getClientId() != null) {
                try {
                    car.setClient(clientApi.findClientById(car.getClientId()));
                } catch (Exception e) {
                    // Gérer l'exception si le client n'est pas trouvé ou service down
                    // Pour le TP, on ignore ou on log
                    System.err.println("Client not found for car " + car.getId());
                }
            }
        }
        return cars;
    }

    @GetMapping("/byClient/{clientId}")
    public List<Car> findByClient(@PathVariable Long clientId) {
        List<Car> cars = repo.findByClientId(clientId);

        // Même client pour toutes les voitures de ce clientId
        if (!cars.isEmpty()) {
            try {
                // Optimization: fetch client once
                com.example.car.entities.Client client = clientApi.findClientById(clientId);
                for (Car car : cars) {
                    car.setClient(client);
                }
            } catch (Exception e) {
                System.err.println("Client not found: " + clientId);
            }
        }
        return cars;
    }
}
