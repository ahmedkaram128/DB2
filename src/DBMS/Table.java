package DBMS;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;

public class Table implements Serializable
{
	private String name;
	private String[] columnsNames;
	private int pageCount;
	private int recordsCount;
	private ArrayList<String> trace;
	private ArrayList<String> indexedColumns;
	
	public Table(String name, String[] columnsNames) 
	{
		super();
		this.name = name;
		this.columnsNames = columnsNames;
		this.trace = new ArrayList<String>();
		this.trace.add("Table created name:" + name + ", columnsNames:"
				+ Arrays.toString(columnsNames));
		this.indexedColumns = new ArrayList<String>();
	}


	@Override
	public String toString() 
	{
		return "Table [name=" + name + ", columnsNames="
				+ Arrays.toString(columnsNames) + ", pageCount=" + pageCount
				+ ", recordsCount=" + recordsCount + "]";
	}
	
	public void insert(String []record)
	{
		long startTime = System.currentTimeMillis();
		Page current = FileManager.loadTablePage(this.name, pageCount-1);
		if(current==null||!current.insert(record))
		{
			current = new Page();
			current.insert(record);
			pageCount++;
		}
		FileManager.storeTablePage(this.name, pageCount-1, current);
		recordsCount++;
		updateBitMapIndices(record);
		long stopTime = System.currentTimeMillis();
		this.trace.add("Inserted:"+ Arrays.toString(record)+", at page number:"+(pageCount-1)
				+", execution time (mil):"+(stopTime - startTime));
	}
	
	public String[] fixCond(String[] cols, String[] vals)
	{
		String[] res = new String[columnsNames.length];
		for(int i=0;i<res.length;i++)
		{
			for(int j=0;j<cols.length;j++)
			{
				if(columnsNames[i].equals(cols[j]))
				{
					res[i]=vals[j];
				}
			}
		}
		return res;
	}
	
	public ArrayList<String []> select(String[] cols, String[] vals)
	{
		String[] cond = fixCond(cols, vals);
		String tracer ="Select condition:"+Arrays.toString(cols)+"->"+Arrays.toString(vals);
		ArrayList<ArrayList<Integer>> pagesResCount = new ArrayList<ArrayList<Integer>>();
		ArrayList<String []> res = new ArrayList<String []>();
		long startTime = System.currentTimeMillis();
		for(int i=0;i<pageCount;i++)
		{
			Page p = FileManager.loadTablePage(this.name, i);
			ArrayList<String []> pRes = p.select(cond);
			if(pRes.size()>0)
			{
				ArrayList<Integer> pr = new ArrayList<Integer>();
				pr.add(i);
				pr.add(pRes.size());
				pagesResCount.add(pr);
				res.addAll(pRes);
			}
		}
		long stopTime = System.currentTimeMillis();
		tracer +=", Records per page:" + pagesResCount+", records:"+res.size()
				+", execution time (mil):"+(stopTime - startTime);
		this.trace.add(tracer);
		return res;
	}
	
	public ArrayList<String []> select(int pageNumber, int recordNumber)
	{
		String tracer ="Select pointer page:"+pageNumber+", record:"+recordNumber;
		ArrayList<String []> res = new ArrayList<String []>();
		long startTime = System.currentTimeMillis();
		Page p = FileManager.loadTablePage(this.name, pageNumber);
		ArrayList<String []> pRes = p.select(recordNumber);
		if(pRes.size()>0)
		{
			res.addAll(pRes);
		}
		long stopTime = System.currentTimeMillis();
		tracer+=", total output count:"+res.size()
				+", execution time (mil):"+(stopTime - startTime);
		this.trace.add(tracer);
		return res;
	}
	
	
	public ArrayList<String []> select()
	{
		ArrayList<String []> res = new ArrayList<String []>();
		long startTime = System.currentTimeMillis();
		for(int i=0;i<pageCount;i++)
		{
			Page p = FileManager.loadTablePage(this.name, i);
			res.addAll(p.select());
		}
		long stopTime = System.currentTimeMillis();
		this.trace.add("Select all pages:" + pageCount+", records:"+recordsCount
				+", execution time (mil):"+(stopTime - startTime));
		return res;
	}
	
	
	
	
	
	
	public String getFullTrace() 
	{
		String res = "";
		for(int i=0;i<this.trace.size();i++)
		{
			res+=this.trace.get(i)+"\n";
		}
		Collections.sort(indexedColumns);

		return res
		        + "Pages Count: "
		        + pageCount
		        + ", Records Count: "
		        + recordsCount
		        + ", Indexed Columns: "
		        + indexedColumns;
	}
	
	public String getLastTrace() 
	{
		return this.trace.get(this.trace.size()-1);
	}
	
	public int getColumnIndex(String columnName)
	{
	    for(int i = 0; i < columnsNames.length; i++)
	    {
	        if(columnsNames[i].equals(columnName))
	        {
	            return i;
	        }
	    }

	    return -1;
	}
	
	public void createBitMapIndex(String columnName)
	{
		long startTime = System.currentTimeMillis();
		
		int colIndex = getColumnIndex(columnName);

	    if(colIndex == -1)
	        return;

	    BitmapIndex bitmap = new BitmapIndex(columnName);
	    ArrayList<String> uniqueValues = new ArrayList<String>();

	    ArrayList<String[]> records =new ArrayList<String[]>();

	    for(int i = 0; i < pageCount; i++)
	    {
	        Page p = FileManager.loadTablePage(this.name, i);

	        records.addAll(p.select());
	    }



	    for(String[] record : records)
	    {
	        if(!uniqueValues.contains(record[colIndex]))
	        {
	            uniqueValues.add(record[colIndex]);
	        }
	    }

	    for(String value : uniqueValues)
	    {
	        String bits = "";

	        for(String[] record : records)
	        {
	            if(record[colIndex].equals(value))
	            {
	                bits += "1";
	            }
	            else
	            {
	                bits += "0";
	            }
	        }

	        bitmap.put(value, bits);
	    }

	    FileManager.storeTableIndex(this.name, columnName, bitmap);

	    if(!indexedColumns.contains(columnName))
	    {
	        indexedColumns.add(columnName);
	    }

	    long stopTime = System.currentTimeMillis();
	    trace.add("Index created for column: " + columnName + ", execution time (mil):" + (stopTime - startTime));
	}
	
	public String getValueBits(String colName, String value)
	{
	    BitmapIndex bitmap =
	            FileManager.loadTableIndex(this.name, colName);

	    if(bitmap == null)
	    {
	        return null;
	    }

	    String bits = bitmap.getBitmap(value);

	    if(bits == null)
	    {
	        bits = "";

	        for(int i = 0; i < recordsCount; i++)
	        {
	            bits += "0";
	        }
	    }

	    return bits;
	}
	
	
	public String[] getRecordByIndex(int index)
	{
	    int currentIndex = 0;

	    for(int i = 0; i < pageCount; i++)
	    {
	        Page p = FileManager.loadTablePage(this.name, i);

	        ArrayList<String[]> records = p.select();

	        for(int j = 0; j < records.size(); j++)
	        {
	            if(currentIndex == index)
	            {
	                return records.get(j);
	            }

	            currentIndex++;
	        }
	    }

	    return null;
	}
	
	
	public String andBits(String bits1, String bits2)
	{
	    String result = "";

	    for(int i = 0; i < bits1.length(); i++)
	    {
	        if(bits1.charAt(i) == '1'
	                && bits2.charAt(i) == '1')
	        {
	            result += "1";
	        }
	        else
	        {
	            result += "0";
	        }
	    }

	    return result;
	}
	
	
	/*public void reBitMapIndices()
	{
	    ArrayList<String> cols =new ArrayList<String>(indexedColumns);
	    Collections.sort(cols);

	    for(String col : cols)
	    {
	        createBitMapIndex(col);
	    }
	} */
	
	
	public void updateBitMapIndices(String[] record)
	{
	    for(String column : indexedColumns)
	    {
	        BitmapIndex bitmap = FileManager.loadTableIndex(this.name, column);

	        int colIndex = getColumnIndex(column);

	        String insertedValue = record[colIndex];

	        HashMap<String, String> map =bitmap.getIndex();

	        ArrayList<String> values = new ArrayList<String>(map.keySet());

	        for(String value : values)
	        {
	            String bits = map.get(value);

	            if(value.equals(insertedValue))
	            {
	                bits += "1";
	            }
	            else
	            {
	                bits += "0";
	            }

	            bitmap.put(value, bits);
	        }

	        if(!map.containsKey(insertedValue))
	        {
	            String bits = "";

	            for(int i = 0; i < recordsCount - 1; i++)
	            {
	                bits += "0";
	            }

	            bits += "1";

	            bitmap.put(insertedValue, bits);
	        }

	        FileManager.storeTableIndex( this.name,column,bitmap);
	    }
	}
	
	
	public ArrayList<String[]> selectIndex(String[] cols, String[] vals)
	{
	    ArrayList<String[]> result = new ArrayList<String[]>();

	    long startTime = System.currentTimeMillis();

	    String finalBits = null;

	    boolean usedIndex = false;

	    for(int i = 0; i < cols.length; i++)
	    {
	        BitmapIndex bitmap =
	                FileManager.loadTableIndex(this.name, cols[i]);

	        if(bitmap != null)
	        {
	            usedIndex = true;

	            String bits = bitmap.getBitmap(vals[i]);

	            if(bits == null)
	            {
	                bits = "";

	                for(int j = 0; j < recordsCount; j++)
	                {
	                    bits += "0";
	                }
	            }

	            if(finalBits == null)
	            {
	                finalBits = bits;
	            }
	            else
	            {
	                finalBits = andBits(finalBits, bits);
	            }
	        }
	    }

	    if(usedIndex && finalBits != null)
	    {
	        for(int i = 0; i < finalBits.length(); i++)
	        {
	            if(finalBits.charAt(i) == '1')
	            {
	                String[] rec = getRecordByIndex(i);

	                String[] cond = fixCond(cols, vals);

	                boolean flag = true;

	                for(int j = 0; j < cond.length; j++)
	                {
	                    if(cond[j] != null)
	                    {
	                        if(!cond[j].equals(rec[j]))
	                        {
	                            flag = false;
	                            break;
	                        }
	                    }
	                }

	                if(flag)
	                {
	                    result.add(rec);
	                }
	            }
	        }
	    }
	    else
	    {
	        result = select(cols, vals);
	    }

	    long stopTime = System.currentTimeMillis();

	    ArrayList<String> indexed =
	            new ArrayList<String>();

	    ArrayList<String> nonIndexed =
	            new ArrayList<String>();

	    for(int i = 0; i < cols.length; i++)
	    {
	        BitmapIndex bitmap =
	                FileManager.loadTableIndex(this.name, cols[i]);

	        if(bitmap != null)
	        {
	            indexed.add(cols[i]);
	        }
	        else
	        {
	            nonIndexed.add(cols[i]);
	        }
	    }
	    
	    Collections.sort(indexed);
	    Collections.sort(nonIndexed);

	    String tracer =
	            "Select index condition:"
	            + Arrays.toString(cols)
	            + "->"
	            + Arrays.toString(vals)
	            + ", Indexed columns:"
	            + indexed
	            + ", Indexed selection count:";

	    if(finalBits != null)
	    {
	        int count = 0;

	        for(int i = 0; i < finalBits.length(); i++)
	        {
	            if(finalBits.charAt(i) == '1')
	            {
	                count++;
	            }
	        }

	        tracer += count;
	    }
	    else
	    {
	        tracer += 0;
	    }

	    if(nonIndexed.size() > 0)
	    {
	        tracer += ", Non Indexed:" + nonIndexed;
	    }

	    tracer += ", Final count:"
	            + result.size()
	            + ", execution time (mil):"
	            + (stopTime - startTime);

	    trace.add(tracer);

	    return result;
	}
	

	
	public String[] getRecordFromTrace(int index)
	{
	    int count = 0;

	    for(String tr : trace)
	    {
	        if(tr.startsWith("Inserted:"))
	        {
	            int start = tr.indexOf("[");
	            int end = tr.indexOf("]");

	            String rec =
	                    tr.substring(start + 1, end);

	            String[] vals =
	                    rec.split(", ");

	            if(count == index)
	            {
	                return vals;
	            }

	            count++;
	        }
	    }

	    return null;
	}
	
	
	
	public ArrayList<String[]> validateRecords()
	{
	    ArrayList<String[]> missing =
	            new ArrayList<String[]>();

	    int expectedPages = pageCount;

	    for(int i = 0; i < expectedPages; i++)
	    {
	        Page p =
	                FileManager.loadTablePage(this.name, i);

	        if(p == null)
	        {
	            int start =
	                    i * DBApp.dataPageSize;

	            int end =
	                    Math.min(start + DBApp.dataPageSize,
	                            recordsCount);

	            for(int j = start; j < end; j++)
	            {
	                missing.add(
	                        getRecordFromTrace(j)
	                );
	            }
	        }
	    }

	    trace.add(
	            "Validating records: "
	            + missing.size()
	            + " records missing."
	    );

	    return missing;
	}
	
	
	
	
	
	public void recoverRecords(
	        ArrayList<String[]> missing)
	{
	    ArrayList<Integer> recoveredPages =
	            new ArrayList<Integer>();

	    HashMap<Integer, Page> pages =
	            new HashMap<Integer, Page>();

	    for(int i = 0; i < missing.size(); i++)
	    {
	        String[] rec = missing.get(i);

	        int recordIndex =
	                Integer.parseInt(
	                        rec[0].substring(1)
	                );

	        int pageNumber =
	                recordIndex / DBApp.dataPageSize;

	        Page p = pages.get(pageNumber);

	        if(p == null)
	        {
	            p = new Page();

	            pages.put(pageNumber, p);

	            recoveredPages.add(pageNumber);
	        }

	        p.insert(rec);
	    }

	    for(Integer pageNum : pages.keySet())
	    {
	        FileManager.storeTablePage(
	                this.name,
	                pageNum,
	                pages.get(pageNum)
	        );
	    }

	    Collections.sort(recoveredPages);

	    trace.add(
	            "Recovering "
	            + missing.size()
	            + " records in pages: "
	            + recoveredPages
	            + "."
	    );
	}
	
	
}
