package oop;

import catdog.car.AutomaticCar;
import catdog.car.Car;
import catdog.car.MechanicCar;

public class Main {

  public static void main(String[] args) {
    Car mechanicCar = new MechanicCar();
    mechanicCar.changeTransmission();
    mechanicCar.move();

    Car automaticCar = new AutomaticCar();
    automaticCar.changeTransmission();
    automaticCar.move();
  }
}
