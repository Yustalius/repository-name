package catdog.animal;

public class Dog extends Animal {

  public Dog(String name) {
    super(name);
  }

  public void play() {
    System.out.println(name + " приносит палку");
  }

  @Override
  public void makeSound() {
    System.out.println(name + " лает");
  }
}
