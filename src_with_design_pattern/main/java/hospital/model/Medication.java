package hospital.model;
import hospital.validation.ValidationRules;

public class Medication 
{
    private final String medicationID;
    private final String name;
    private final String category;
    private int stock;
    private int reorderLevel;
    private Money unitPrice;

    public Medication(String medicationID,String name,String category,int stock,int reorderLevel,Money unitPrice)
    {
        this.medicationID = ValidationRules.identifier(medicationID, "Medication ID");
        this.name = ValidationRules.requiredText(name, "Medication name", 100);
        this.category = ValidationRules.requiredText(category, "Medication category", 100);
        ValidationRules.nonNegative(stock, "Stock");
        this.stock = stock;
        ValidationRules.nonNegative(reorderLevel, "Reorder level");
        this.reorderLevel = reorderLevel;
        ValidationRules.nonNegative(unitPrice, "Unit price");
        this.unitPrice = unitPrice;
    }

    public String getMedicationID(){
        return this.medicationID;
    }
    public String getName(){
        return this.name;
    }
    public String getCategory(){
        return this.category;
    }
    public int getStock(){
        return this.stock;
    }
    public int getReorderLevel(){
        return this.reorderLevel;
    }
    public Money getUnitPrice(){
        return this.unitPrice;
    }

    public boolean hasStock()
    {
        if(this.stock > 0)
            return true;
        else return false;
    }
    
    public boolean isLowStock()
    {
        if(this.stock <= this.reorderLevel)
            return  true;
        else return false;
    }

    public void addStock(int quantity)
    {   
        ValidationRules.positive(quantity, "Quantity");
        this.stock = this.stock + quantity;
    }
    
    public void reduceStock(int quantity)
    {
        ValidationRules.positive(quantity, "Quantity");
        if(quantity > this.stock)
            throw new IllegalArgumentException("Insufficient Stock");
        this.stock = this.stock - quantity;
    }

    public void updateReorderLevel(int newReorderLevel)
    {
        ValidationRules.nonNegative(newReorderLevel, "Reorder level");
        this.reorderLevel = newReorderLevel;
    }

    public void updateUnitPrice(Money newUnitPrice)
    {
        ValidationRules.nonNegative(newUnitPrice, "Unit price");
        this.unitPrice = newUnitPrice;
    }
}
