package Pharmacy;
import Money.Money;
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
        if(medicationID==null || medicationID.isBlank())
            throw new IllegalArgumentException("Invalid Medecation ID");
        this.medicationID = medicationID;
        if(name==null || name.isBlank())
            throw new IllegalArgumentException("Invalid Medecation Name");
        this.name = name;
        if(category==null || category.isBlank())
            throw new IllegalArgumentException("Invalid Medecation Categoty");
        this.category = category;
        if(stock < 0)
            throw new IllegalArgumentException("Stock Cannot be negative");
        this.stock = stock;
        if(reorderLevel < 0)
            throw new IllegalArgumentException("Reorder Level cannot be negative");
        this.reorderLevel = reorderLevel;
        if(unitPrice==null)
            throw new IllegalArgumentException("Unit Price Cannot Be NUll");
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
        if(quantity <= 0)
            throw new IllegalArgumentException("Quantity Of Medication Must be Positive");
        this.stock = this.stock + quantity;
    }
    
    public void reduceStock(int quantity)
    {
        if(quantity <= 0)
            throw new IllegalArgumentException("Quantity Of Medication Must be Positive");
        if(quantity > this.stock)
            throw new IllegalArgumentException("Insufficient Stock");
        this.stock = this.stock - quantity;
    }

    public void updateReorderLevel(int newReorderLevel)
    {
        if(newReorderLevel < 0)
            throw new IllegalArgumentException("Record Level Cannot Be Negative");
        this.reorderLevel = newReorderLevel;
    }

    public void updateUnitPrice(Money newUnitPrice)
    {
        if(newUnitPrice==null)
            throw new IllegalArgumentException("Unit Price Mustn't be null");
        this.unitPrice = newUnitPrice;
    }
}
