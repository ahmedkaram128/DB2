package DBMS;

import java.io.Serializable;
import java.util.HashMap;

public class BitmapIndex implements Serializable {
	public String columnName;
	public HashMap <String, String> index;
	
	public BitmapIndex(String columnName)
    {
        this.columnName = columnName;

        this.index = new HashMap<String, String>();
    }
	
	
	public void put(String val, String bitMap){
		index.put(val,bitMap);
	}
	
	 public String getBitmap(String value){
	    
	        return index.get(value);
	    }

	    public HashMap<String, String> getIndex(){
	    
	        return index;
	    }
	    
	    public String toString(){
	    
	        return index.toString();
	    }
	
}
