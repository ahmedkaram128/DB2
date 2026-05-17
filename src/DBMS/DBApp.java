package DBMS;

import java.io.IOException;
import java.util.ArrayList;

public class DBApp
{
	static int dataPageSize = 2;


	public static void createTable(String tableName, String[] columnsNames)
	{
		Table t = new Table(tableName, columnsNames);
		FileManager.storeTable(tableName, t);
	}

	public static void insert(String tableName, String[] record)
	{
		Table t = FileManager.loadTable(tableName);
		t.insert(record);
		FileManager.storeTable(tableName, t);
	}

	public static ArrayList<String []> select(String tableName)
	{
		Table t = FileManager.loadTable(tableName);
		ArrayList<String []> res = t.select();
		FileManager.storeTable(tableName, t);
		return res;
	}

	public static ArrayList<String []> select(String tableName, int pageNumber, int recordNumber)
	{
		Table t = FileManager.loadTable(tableName);
		ArrayList<String []> res = t.select(pageNumber, recordNumber);
		FileManager.storeTable(tableName, t);
		return res;
	}

	public static ArrayList<String []> select(String tableName, String[] cols, String[] vals)
	{
		Table t = FileManager.loadTable(tableName);
		ArrayList<String []> res = t.select(cols, vals);
		FileManager.storeTable(tableName, t);
		return res;
	}

	public static String getFullTrace(String tableName)
	{
		Table t = FileManager.loadTable(tableName);
		String res = t.getFullTrace();
		return res;
	}

	public static String getLastTrace(String tableName)
	{
		Table t = FileManager.loadTable(tableName);
		String res = t.getLastTrace();
		return res;
	}
	
	// ms2 imp
	
	public static void createBitMapIndex(String tableName, String columnName)
	{
	    Table t = FileManager.loadTable(tableName);

	    t.createBitMapIndex(columnName);

	    FileManager.storeTable(tableName, t);
	}
	
	
	public static String getValueBits(String tableName, String colName, String value){
           
Table t = FileManager.loadTable(tableName);

return t.getValueBits(colName, value);
}
	
	
	public static ArrayList<String[]> selectIndex(
	        String tableName,
	        String[] cols,
	        String[] vals)
	{
	    Table t = FileManager.loadTable(tableName);

	    ArrayList<String[]> result =
	            t.selectIndex(cols, vals);

	    FileManager.storeTable(tableName, t);

	    return result;
	}
	
	
	public static ArrayList<String[]> validateRecords(String tableName)
	{
	    Table t = FileManager.loadTable(tableName);

	    ArrayList<String[]> missing =
	            t.validateRecords();

	    FileManager.storeTable(tableName, t);

	    return missing;
	}
	
	public static void recoverRecords(
	        String tableName,
	        ArrayList<String[]> missing)
	{
	    Table t = FileManager.loadTable(tableName);

	    t.recoverRecords(missing);

	    FileManager.storeTable(tableName, t);
	}
	
	
	public static void main(String []args) throws IOException
	{
	    FileManager.reset();

	    String[] cols = {"id","name","major","semester","gpa"};
	    createTable("student", cols);
	    String[] r1 = {"1", "stud1", "CS", "5", "0.9"};
	    insert("student", r1);

	    String[] r2 = {"2", "stud2", "BI", "7", "1.2"};
	    insert("student", r2);

	    String[] r3 = {"3", "stud3", "CS", "2", "2.4"};
	    insert("student", r3);

	    createBitMapIndex("student", "gpa");
	    createBitMapIndex("student", "major");

	    System.out.println("Bitmap of the value of CS from the major index: " + getValueBits("student", "major", "CS"));
	    System.out.println("Bitmap of the value of 1.2 from the gpa index: " + getValueBits("student", "gpa", "1.2"));

	    String[] r4 = {"4", "stud4", "CS", "9", "1.2"};
	    insert("student", r4);

	    String[] r5 = {"5", "stud5", "BI", "4", "3.5"};
	    insert("student", r5);

	    System.out.println("After new insertions:");
	    System.out.println("Bitmap of the value of CS from the major index: " + getValueBits("student", "major", "CS"));
	    System.out.println("Bitmap of the value of 1.2 from the gpa index: " + getValueBits("student", "gpa", "1.2"));

	    System.out.println("Output of selection using index when all columns of the select conditions are indexed:");
	    ArrayList<String[]> result1 = selectIndex("student", new String[] {"major","gpa"}, new String[] {"CS","1.2"});
	    for (String[] array : result1) {
	        for (String str : array) {
	            System.out.print(str + " ");
	        }
	        System.out.println();
	    }
	    System.out.println("Last trace of the table: " + getLastTrace("student"));
	    System.out.println("------------------------------------");

	    System.out.println("Output of selection using index when only one column of the columns of the select conditions are indexed:");
	    ArrayList<String[]> result2 = selectIndex("student", new String[] {"major","semester"}, new String[] {"CS","5"});
	    for (String[] array : result2) {
	        for (String str : array) {
	            System.out.print(str + " ");
	        }
	        System.out.println();
	    }
	    System.out.println("Last trace of the table: " + getLastTrace("student"));
	    System.out.println("------------------------------------");

	    System.out.println("Output of selection using index when some of the columns of the select conditions are indexed:");
	    ArrayList<String[]> result3 = selectIndex("student", new String[] {"major","semester","gpa"}, new String[] {"CS","5","0.9"});
	    for (String[] array : result3) {
	        for (String str : array) {
	            System.out.print(str + " ");
	        }
	        System.out.println();
	    }
	    System.out.println("Last trace of the table: " + getLastTrace("student"));
	    System.out.println("------------------------------------");

	    System.out.println("Full Trace of the table:");
	    System.out.println(getFullTrace("student"));

	    System.out.println("------------------------------------");
	    System.out.println("The trace of the Tables Folder:");
	    System.out.println(FileManager.trace());
	}

	
}
