# Monthly Electricity Usage Calculator (Java Web App)

A small Java web application. Choose appliances, enter their power (watts) and average hours used per day, and calculate monthly electricity consumption (kWh) and an estimated bill.

## Features

- **Domestic or Commercial connection:** select a connection type and enter its rate per unit. The bill uses the rate for the selected connection.
- **Built-in appliance types:** Light, Fan, Television, Air Conditioner, Refrigerator and Water Heater.
- **Custom appliances:** add an appliance not in the list, provide its name and set its load factor (1–100%).
- **Multiple appliance rows:** add and remove rows in the browser.
- **Monthly summary:** total units, estimated bill and biggest energy consumer.
- **Input validation:** invalid values are reported in the page instead of crashing the server.
- **Local web server:** uses the HTTP server included with the JDK. No Tomcat, Maven or external libraries are required.

## Requirements

- Java 11 or newer
- A terminal and a web browser

## Run the application

Open a terminal in the repository root (the folder containing `src`).

**Windows (Command Prompt):**
```bat
mkdir out
javac -d out src\electricity\exception\*.java src\electricity\model\*.java src\electricity\service\*.java src\electricity\web\*.java
java -cp out electricity.web.Main
```

**Linux / macOS:**
```bash
mkdir -p out
javac -d out src/electricity/*/*.java
java -cp out electricity.web.Main
```

Then open **http://localhost:8080** in your browser. Press `Ctrl+C` in the terminal to stop the server.

If port 8080 is busy, choose another port:
```bash
java -cp out electricity.web.Main 9090
```
Then open http://localhost:9090.

## Project structure

```text
JAVA-PBL/
├── README.md
├── .gitignore
└── src/
    └── electricity/
        ├── exception/
        │   └── InvalidInputException.java
        ├── model/
        │   ├── EnergyConsumer.java
        │   ├── Appliance.java
        │   ├── ConnectionType.java
        │   ├── Light.java
        │   ├── Fan.java
        │   ├── Television.java
        │   ├── AirConditioner.java
        │   ├── Refrigerator.java
        │   ├── WaterHeater.java
        │   └── CustomAppliance.java
        ├── service/
        │   ├── ApplianceFactory.java
        │   └── UsageCalculator.java
        └── web/
            ├── Main.java
            ├── CalculatorHandler.java
            ├── FormParser.java
            └── PageBuilder.java
```

## Object-oriented programming concepts

| Concept | Implementation |
|---|---|
| Class and object | Appliance and UsageCalculator classes; appliance entries are objects |
| Encapsulation | Private fields and validated getters/setters in Appliance |
| Abstraction | Appliance is an abstract class with abstract type and duty-cycle methods |
| Inheritance | Appliance subclasses include Light, Fan, Television, AirConditioner, Refrigerator, WaterHeater and CustomAppliance |
| Interface | EnergyConsumer is implemented by Appliance |
| Polymorphism | UsageCalculator works with Appliance references while each subtype supplies its own duty cycle |
| Enum | ConnectionType defines DOMESTIC and COMMERCIAL |
| Exception handling | InvalidInputException handles invalid input with friendly messages |
| Packages | Code is separated into exception, model, service and web packages |

## Calculation

```text
Units per day   = watts × hours per day × quantity × duty cycle ÷ 1000
Units per month = units per day × number of days
Estimated bill  = units per month × rate per unit
```

The duty cycle is an approximate fraction of rated power used on average. These are simplified classroom assumptions, not measured values:

| Appliance | Duty cycle |
|---|---:|
| Light | 1.0 |
| Television | 1.0 |
| Fan | 0.8 |
| Air Conditioner | 0.6 |
| Water Heater | 0.5 |
| Refrigerator | 0.4 (counted as 24 hours/day) |
| Custom | User-defined load factor |

The default rates (₹7 Domestic and ₹10 Commercial) are placeholders. Enter the rate applicable to your electricity tariff. Actual consumption and bills may differ.

## License

No license has been specified yet.
