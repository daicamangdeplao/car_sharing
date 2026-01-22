package carsharing;

import carsharing.dao.*;
import carsharing.entity.Car;
import carsharing.entity.Company;
import carsharing.entity.Customer;
import carsharing.entity.Nameable;

import java.util.*;

public class LoginPage {

    public static final int EXIT_OR_BACK = 0;
    private final CompanyDAO companyDAO = new CompanyDAOImpl();
    private final CustomerDAO customerDAO = new CustomerDAOImpl();
    private final CarDAO carDAO = new CarDAOImpl();

    private static final String FLOW_CHART = """
            +----------------+     +----------------+     +----------------+
            |                |     |                |     |                |
            |   MAIN MENU    |---->|  MANAGER MENU  |---->|  COMPANY MENU  |
            |                |     |                |     |                |
            +----------------+     +----------------+     +----------------+
                    |                                            ^
                    |                                            |
                    v                                            |
            +----------------+                                   |
            |                |                                   |
            | CUSTOMER MENU  |-----------------------------------+
            |                |
            +----------------+

            Navigation:
            - Use '0' to go back to previous menu
            - Use '1', '2', '3' to select options
            """;

    // Level 1
    private static final String MAIN_MENU = """
            1. Log in as a manager
            2. Log in as a customer
            3. Create a customer
            0. Exit
            """;

    // Level 2
    private static final String MANAGER_MENU = """
            1. Company list
            2. Create a company
            0. Back
            """;

    // Level 2
    private static final String CUSTOMER_MENU = """
            1. Rent a car
            2. Return a rented car
            3. My rented car
            0. Back
            """;

    // Level 3
    private static final String COMPANY_MENU = """
            1. Car list
            2. Create a car
            0. Back
            """;

    private static final Map<String, String> MENU_MAP = Map.of(
            "main_menu", MAIN_MENU,
            "customer_menu", CUSTOMER_MENU,
            "manager_menu", MANAGER_MENU,
            "company_menu", COMPANY_MENU
    );

    private static final String COMPANY_LIST_EMPTY_MSG = "The company list is empty!";
    private static final String CUSTOMER_LIST_EMPTY_MSG = "The customer list is empty!";
    private static final String COMPANY_NAME_INPUT_MSG = "Enter the company name:";
    private static final String CAR_LIST_EMPTY_MSG = "The car list is empty!";
    private static final String CAR_NAME_INPUT_MSG = "Enter the car name:";

    private static final int LOG_IN_AS_MANAGER = 1;
    private static final int LOG_IN_AS_CUSTOMER = 2;
    private static final int CREATE_CUSTOMER = 3;

    private static final int LIST_COMPANY = 1;
    private static final int CREATE_COMPANY = 2;

    private static final int LIST_CAR = 1;
    private static final int CREATE_CAR = 2;

    // customer_menu
    private static final int RENT_CAR = 1;
    private static final int RETURN_RENTED_CAR = 2;
    private static final int MY_RENTED_CAR = 3;

    private final Deque<String> pages = new ArrayDeque<>();
    private int selectedCompanyId = -1;
    private String selectedCompanyName = "";

    private int selectedCustomerId = -1;
    private String selectedCustomerName = "";

    public void login() {
        pages.push("main_menu");

        Scanner scanner = new Scanner(System.in);
        int userSelection = Integer.parseInt(scanner.nextLine());

        while (true) {
            if (userSelection == EXIT_OR_BACK && isAtMainMenu()) {               // The user stands at the ``main_menu`` and he wants to exit the program
                pages.pop();    // remove the top element (first) from the stack
                System.out.println("Goodbye!");
                break; // To exit the loop completely, i.e., turn off the program
            } else if (userSelection == EXIT_OR_BACK && isAtManagerMenu()) {     // The user stands at the ``manager_menu`` and he wants to go back to the ``main_menu``
                pages.pop();
                printMainMenu();
            } else if (userSelection == EXIT_OR_BACK && isAtCompanyMenu()) {     // The user stands at the ``company_menu``, and he wants to go back to the ``manager_menu``
                pages.pop();
                selectedCompanyId = -1;
                selectedCompanyName = "";
                printManagerMenu();
            } else if (userSelection == EXIT_OR_BACK && isStandingAtMenu("customer_menu")) {
                pages.pop();
                printPagePeak();
                selectedCustomerId = -1;
                selectedCustomerName = "";
            } else if (userSelection == LOG_IN_AS_MANAGER && isStandingAtMenu("main_menu")) {
                pages.push("manager_menu");
                printManagerMenu();
            } else if (userSelection == LOG_IN_AS_CUSTOMER && isStandingAtMenu("main_menu")) {
                List<Customer> customers = customerDAO.findAll();
                if (customers.isEmpty()) {
                    System.out.println(CUSTOMER_LIST_EMPTY_MSG);
                    pages.pop();
                    printMainMenu();
                } else {
                    System.out.println("\nCustomer list:");
                    printList(customers);

                    int customerSelection = Integer.parseInt(scanner.nextLine());
                    if (customerSelection == EXIT_OR_BACK) {
                        printMainMenu();
                    } else if (customerSelection > EXIT_OR_BACK && customerSelection <= customers.size()) {
                        selectedCustomerId = customers.get(customerSelection - 1).getId();
                        selectedCustomerName = customers.get(customerSelection - 1).getName();
                        pages.push("customer_menu");
                        printCustomerMenu();
                    }
                }
            } else if (userSelection == CREATE_CUSTOMER && isStandingAtMenu("main_menu")) {
                System.out.println("Enter the customer name:");
                String customerName = scanner.nextLine();
                customerDAO.save(customerName);
                printMainMenu();
            } else if (userSelection == MY_RENTED_CAR && isStandingAtMenu("customer_menu")) {
                Customer customer = customerDAO.findById(selectedCustomerId).orElse(null);
                if (customer == null || customer.getRentedCarId() == 0) {
                    System.out.println("\nYou didn't rent a car!");
                } else {
                    System.out.println("\nYour rented car:");
                    Car car = carDAO.findById(customer.getRentedCarId()).orElse(null);
                    assert car != null: "Car not found!";
                    System.out.println(car.getName());

                    System.out.println("Company:");
                    Company company = companyDAO.findById(car.getCompanyId()).orElse(null);
                    System.out.println(company.getName());
                }
                printCustomerMenu();
            } else if (userSelection == RETURN_RENTED_CAR && isStandingAtMenu("customer_menu")) {
                Customer customer = customerDAO.findById(selectedCustomerId).orElse(null);
                if (customer == null || customer.getRentedCarId() == 0) {
                    System.out.println("\nYou didn't rent a car!");
                    printCustomerMenu();
                } else {
                    System.out.println("\nYou've returned a rented car!");
                    customer.setRentedCarId(0);
                    customerDAO.update(customer);
                    printCustomerMenu();
                }
            } else if (userSelection == RENT_CAR && isStandingAtMenu("customer_menu")) {
                Customer customer = customerDAO.findById(selectedCustomerId).orElse(null);

                if (customer.getRentedCarId() > 0) {
                    System.out.println("\nYou've already rented a car!");
                } else {
                    System.out.println("\nChoose a company:");
                    List<Company> companies = companyDAO.findAll();
                    if (companies.isEmpty()) {
                        System.out.println(COMPANY_LIST_EMPTY_MSG);
                    } else {
                        for (int i = 0; i < companies.size(); i++) {
                            System.out.println((i + 1) + ". " + companies.get(i).getName());
                        }
                        System.out.println("0. Back");
                    }
                    int companyId = Integer.parseInt(scanner.nextLine());

                    System.out.println("\nChoose a car:");
                    List<Car> availableCars = printCarList(companyId);
                    Integer carSelectionIndex = Integer.parseInt(scanner.nextLine());

                    if (carSelectionIndex != EXIT_OR_BACK) {
                        Car car = carDAO.findById(carSelectionIndex).orElse(null);
                        assert car != null: "Car not found!";
                        System.out.println("\nYou rented '" + car.getName() + "'");
                        customer.setRentedCarId(car.getId());
                        customerDAO.update(customer);
                    }
                }
                printPagePeak();
            } else if (userSelection == LIST_COMPANY && isStandingAtMenu("manager_menu")) {
                List<Company> companies = companyDAO.findAll();
                if (companies.isEmpty()) {
                    System.out.println(COMPANY_LIST_EMPTY_MSG);
                    printManagerMenu();
                } else {
                    System.out.println("Company list:");
                    printList(companies);

                    int companySelection = Integer.parseInt(scanner.nextLine());
                    if (companySelection == EXIT_OR_BACK) {
                        printManagerMenu();
                    } else if (companySelection > EXIT_OR_BACK && companySelection <= companies.size()) {
                        selectedCompanyId = companies.get(companySelection - 1).getId();
                        selectedCompanyName = companies.get(companySelection - 1).getName();
                        pages.push("company_menu");
                        System.out.println("'" + selectedCompanyName + "' company");
                        printCompanyMenu();
                    }
                }
            } else if (userSelection == CREATE_COMPANY && isAtManagerMenu()) {
                createCompany();
                printManagerMenu();
            } else if (userSelection == LIST_CAR && isAtCompanyMenu()) {
                printCarList();
                System.out.println("'" + selectedCompanyName + "' company");
                printCompanyMenu();
            } else if (userSelection == CREATE_CAR && isAtCompanyMenu()) {
                createCar();
                System.out.println("'" + selectedCompanyName + "' company");
                printCompanyMenu();
            }
            userSelection = Integer.parseInt(scanner.nextLine());
        }
    }

    private void printPagePeak() {
        String thePeek = pages.peek();
        System.out.println();
        System.out.println(MENU_MAP.get(thePeek));
    }

    private void printList(List<? extends Nameable> items) {
        for (int i = 0; i < items.size(); i++) {
            System.out.println((i + 1) + ". " + items.get(i).getName());
        }
        System.out.println("0. Back");
    }

    private boolean isAtMainMenu() {
        return Objects.equals(pages.peek(), "main_menu");
    }

    private boolean isAtManagerMenu() {
        return Objects.equals(pages.peek(), "manager_menu");
    }

    private boolean isAtCustomerMenu() {
        return Objects.equals(pages.peek(), "customer_menu");
    }

    private boolean isAtCompanyMenu() {
        return Objects.equals(pages.peek(), "company_menu");
    }

    private boolean isStandingAtMenu(String menuName) {
        return Objects.equals(pages.peek(), menuName);
    }

//    public void showNextMenu() {
//
//
//        Map<Integer, Consumer<String>> foo = Map.of(
//                1, System.out::println,
//                2, (String element) -> {
//                    String i = "1";
//                    System.out.println(String.join("", element, i));
//                }
//        );
//        if (selections.isEmpty()) {
//            System.out.println(MAIN_MENU);
//            return;
//        }
//    }

//    public void foo() {
//        /**
//         * 0 -> action [EXIT]                               -> Consumer
//         * 0 -> action [BACK]   print MAIN_MENU             -> Consumer
//         *
//         * 1 -> action [PRINT]  LOG_IN_AS_A_MANAGER_MENU    -> Consumer
//         * 2 -> action [PRINT]  List of companies           -> Consumer
//         * 3 -> action [CREATE] A company                   -> Consumer
//         *
//         * */
//    }

    public void printMainMenu() {
        System.out.println();
        System.out.print(MAIN_MENU);
        login();
    }

    private void printManagerMenu() {
        System.out.println();
        System.out.print(MANAGER_MENU);
    }

    private void printCustomerMenu() {
        System.out.println();
        System.out.print(CUSTOMER_MENU);
    }

    private void printCompanyList() {
        List<Company> companies = companyDAO.findAll();
        if (companies.isEmpty()) {
            System.out.println(COMPANY_LIST_EMPTY_MSG);
        } else {
            System.out.println("Company list:");
            for (int i = 0; i < companies.size(); i++) {
                System.out.println((i + 1) + ". " + companies.get(i).getName());
            }
            System.out.println("0. Back");
        }
    }

    private void createCompany() {
        System.out.println(COMPANY_NAME_INPUT_MSG);
        Scanner scanner = new Scanner(System.in);
        String companyName = scanner.nextLine();
        companyDAO.save(companyName);
    }

    private void printCompanyMenu() {
        System.out.println();
        System.out.print(COMPANY_MENU);
    }

    private void printCarList() {
        List<Car> cars = carDAO.findByCompanyId(selectedCompanyId);
        if (cars.isEmpty()) {
            System.out.println(CAR_LIST_EMPTY_MSG);
        } else {
            System.out.println("Car list:");
            for (int i = 0; i < cars.size(); i++) {
                System.out.println((i + 1) + ". " + cars.get(i).getName());
            }
        }
    }

    private List<Car> printCarList(int companyId) {
        List<Car> cars = carDAO.findByCompanyId(companyId);
        List<Customer> customers = customerDAO.findAll();
        List<Integer> rentedCars = customers.stream().map(Customer::getRentedCarId).distinct().toList();

        List<Car> availableCars = new ArrayList<>();
        if (cars.isEmpty()) {
            System.out.println(CAR_LIST_EMPTY_MSG);
        } else {
            for (int i = 0; i < cars.size(); i++) {
                if (!rentedCars.contains(cars.get(i).getId())) {
                    System.out.println((i + 1) + ". " + cars.get(i).getName());
                    availableCars.add(cars.get(i));
                }
            }
            System.out.println("0. Back");
        }
        return availableCars;
    }

    private void createCar() {
        System.out.println(CAR_NAME_INPUT_MSG);
        Scanner scanner = new Scanner(System.in);
        String carName = scanner.nextLine();
        carDAO.save(carName, selectedCompanyId);
        System.out.println("The car was created!");
    }
}
