package com.pluk.services.util;

import com.pluk.services.config.GenericConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Created by c89149 on 10/16/2018.
 */
@Component
public class StringUtility {


    private GenericConfig genericConfig;

    @Autowired
    StringUtility(GenericConfig genericConfig){
        this.genericConfig = genericConfig;

    }

    public boolean isEmpty(String val) {
        return val == null || val.isEmpty();
    }

    public String SpaceFiller(int fillSpaceLength) {

        String spacefill = IntStream.range(0, fillSpaceLength).mapToObj(i -> " ").collect(Collectors.joining(""));
        return spacefill;
    }

    public String addLeadingZero(String data, int size) {
        String returnValue = data;
        while(returnValue.length() < size) {
            returnValue = "0" + returnValue;
        }

        return returnValue;
    }

    public String DateFormatter(String dateToFormat){
        String wholeDate = dateToFormat;
        String year = wholeDate.substring(0,4);
        String month = wholeDate.substring(4,6);
        String day = wholeDate.substring(6,8);
        String dateFormatted = year + "/" + month + "/" + day;
        return dateFormatted;
    }

    public Map dataModel (Map<String, Object> data){

        try {
            DecimalFormat df = new DecimalFormat("#,###.00");
            SimpleDateFormat convertToDate = new SimpleDateFormat("yyyy/MM/dd");
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MMM/yyyy");
            SimpleDateFormat dateFormat2 = new SimpleDateFormat("MM/dd/yyyy");

            if(!data.get("status").equals("0")){
                if(data.get("action").equals("GETPLCY")){

                    for (Map.Entry<String, Object> entry : data.entrySet()) { //convert all DESCRIPTION NOT FOUND to N/A
                        if (!entry.getKey().equals("clients")) {
                            if (entry.getValue().equals("DESCRIPTION NOT FOUND")) {
                                entry.setValue("N/A");
                            }
                        }
                    }
                    //Pound to Dollar - Conflict in Bytes to String
                    String planDescription = (data.get("planDescription").toString()).replace("£", "$");
                    data.put("planDescription", planDescription);

                    //Field Values
                    double currentPremium = Double.parseDouble(data.get("currentPremium").toString());
                    double sumInsured = Double.parseDouble(data.get("sumInsured").toString());

                    data.put("currentPremium", df.format(currentPremium)); // convert to string with 2 decimal points
                    data.put("sumInsured", df.format(sumInsured)); // convert to string with 2 decimal points

                    //Date
                    String riskCommencementDate = "";
                    String firstIssueDate = "";
                    String paidToDate = "";
                    String billedToDate = "";
                    if (!data.get("riskCommencementDate").toString().equals("")) {
                        String getDate = this.DateFormatter(data.get("riskCommencementDate").toString());
                        Date date = convertToDate.parse(getDate);
                        riskCommencementDate = dateFormat2.format(date);

                    }
                    if (!data.get("firstIssueDate").toString().equals("")) {
                        String getDate = this.DateFormatter(data.get("firstIssueDate").toString());
                        Date date = convertToDate.parse(getDate);
                        firstIssueDate = dateFormat2.format(date);

                    }
                    if (!data.get("paidToDate").toString().equals("")) {
                        String getDate = this.DateFormatter(data.get("paidToDate").toString());
                        Date date = convertToDate.parse(getDate);
                        paidToDate = dateFormat2.format(date);
                    }

                    if (!data.get("billedToDate").toString().equals("")) {
                        String getDate = this.DateFormatter(data.get("billedToDate").toString());
                        Date date = convertToDate.parse(getDate);
                        billedToDate = dateFormat2.format(date);
                    }

                    data.put("riskCommencementDate", riskCommencementDate);
                    data.put("firstIssueDate", firstIssueDate);
                    data.put("paidToDate", paidToDate);
                    data.put("billedToDate", billedToDate);

                    //payorWaiver yes/no
                    boolean payorWaiver = false;
                    if (data.get("payorWaiver").toString().equals("Y")) payorWaiver = true; // convert Y/N to true/false
                    else if (data.get("payorWaiver").toString().equals("N")) payorWaiver = false;

                    data.put("payorWaiver", payorWaiver);

                    boolean payorTerm = false;
                    if (data.get("payorTerm").toString().equals("Y")) payorTerm = true; // convert Y/N to true/false
                    else if (data.get("payorTerm").toString().equals("N")) payorTerm = false;

                    data.put("payorTerm", payorTerm);

                    //clientsDateofBirth
                    ArrayList clients = (ArrayList)data.get("clients");
                    ArrayList clientsFinal = new ArrayList();
                    String dateOfBirth = "", dateOfDeath = "";
                    Integer isWithIrrevocable = 0;
                    Integer isWithAssignee = 0;
                    for(int i = 0;  i < clients.size(); i++){
                        Map perClient = ((Map) clients.get(i));
                        if (!perClient.get("clntNum").toString().equals("")) {
                            if(perClient.get("dateOfBirth").toString().equals("99999999")) {//convert to MM/dd/yyyy
                                dateOfBirth = "";
                            }
                            else {
                                String getDate = this.DateFormatter(perClient.get("dateOfBirth").toString());
                                Date date = convertToDate.parse(getDate);
                                dateOfBirth = dateFormat2.format(date);
                            }

                            if(perClient.get("dateOfDeath").toString().equals("99999999")) {//convert to MM/dd/yyyy
                                dateOfDeath = "";
                            }
                            else {
                                String getDate = this.DateFormatter(perClient.get("dateOfDeath").toString());
                                Date date = convertToDate.parse(getDate);
                                dateOfDeath = dateFormat2.format(date);
                            }

                            if(perClient.get("designation").toString().equals("IR")) {
                                isWithIrrevocable++;
                            }

                            if(perClient.get("role").toString().equals("NE")) {
                                isWithAssignee++;
                            }

                        }
                        else {
                            dateOfBirth = "";
                            break;
                        }

                        perClient.put("dateOfBirth", dateOfBirth);
                        perClient.put("dateOfDeath", dateOfDeath);
                        clientsFinal.add(i, perClient);
                    }

                    if(isWithIrrevocable > 0) {
                        data.put("withIrrevocableBeneficiary", true);
                    }
                    else {
                        data.put("withIrrevocableBeneficiary", false);
                    }

                    if(isWithAssignee > 0) {
                        data.put("withAssignee", true);
                    }
                    else {
                        data.put("withAssignee", false);
                    }

                    data.put("clients", clientsFinal);

                }
                else if(data.get("action").equals("GETCLNTB")) {
                    String dateOfBirth = "";
                    if (!data.get("dateOfBirth").toString().equals("")) { // convert to MM/dd/yyyy
                        if(data.get("dateOfBirth").toString().equals("99999999")) {
                            dateOfBirth = "";
                        }
                        else {
                            String getDate = this.DateFormatter(data.get("dateOfBirth").toString());
                            Date date = convertToDate.parse(getDate);
                            dateOfBirth = dateFormat2.format(date);
                        }
                    }

                    data.put("dateOfBirth", dateOfBirth);

                    double attainedAge = Double.parseDouble(data.get("attainedAge").toString()); // convert to number to remove 0 at start

                    data.put("attainedAge", attainedAge);

                    for (Map.Entry<String, Object> entry : data.entrySet()) { //convert all DESCRIPTION NOT FOUND to N/A
                        if (entry.getKey().equals("address")) {
                            ArrayList address = (ArrayList) entry.getValue();
                            for (int i= 0; i < address.size(); i++) {
                                Map<String, Object> perAddress = (Map<String, Object>)address.get(i);
                                for (Map.Entry<String, Object> addressEntry : perAddress.entrySet()) { //convert all DESCRIPTION NOT FOUND to N/A in address
                                    if(addressEntry.getValue().equals("DESCRIPTION NOT FOUND")) {
                                        addressEntry.setValue("N/A");
                                    }
                                }
                            }
                        }
                        else {
                            if(entry.getValue().equals("DESCRIPTION NOT FOUND")){
                                entry.setValue("N/A");
                            }
                        }
                    }

//                    String hrcTag = "";
//                    if (data.get("hrcTag").toString().equals("DESCRIPTION NOT FOUND")) hrcTag = "N/A"; //if convert to N/A if hrc is not found
//                    else hrcTag = data.get("hrcTag").toString();
//
//                    data.put("hrcTag", hrcTag);
//
//                    String strTag = "";
//                    if (data.get("strTag").toString().equals("DESCRIPTION NOT FOUND")) strTag = "N/A"; //if convert to N/A if str is not found
//                    else strTag = data.get("strTag").toString();
//
//                    data.put("strTag", strTag);

                }
                else if(data.get("action").equals("LARTENQ")) {
                    Map<String, Object> lartenqData = (Map<String, Object>) data;
                    double suspense = 0;
                    for (Map.Entry<String, Object> entry : lartenqData.entrySet())
                    {
                        if(this.genericConfig.getLartenqConvertion().stream().anyMatch(o -> o.trim().equals(entry.getKey()))){
                            String ent = entry.getValue().toString(); //convert value to string
                            if(ent.contains("+")) ent = ent.replace("+", ""); //remove sign

                            String entWithDecimal = "0";
                            //if(ent.length() >= 9) entWithDecimal = ent.substring(0, ent.length() - 2) + "." + ent.substring(ent.length() - 2, ent.length());
                            entWithDecimal = ent.substring(0, ent.length() - 2) + "." + ent.substring(ent.length() - 2, ent.length()); //put decimal point before the last two digits
                            double toBeConvertedToDouble = Double.parseDouble(entWithDecimal);
                            if(entry.getKey().equals("lapseX") || entry.getKey().equals("lapseU") || entry.getKey().equals("lapseS")) suspense += toBeConvertedToDouble; //add lapseX, lapseS and lapseU to suspense
                            if(toBeConvertedToDouble != 0) entry.setValue(df.format(toBeConvertedToDouble)); //if value is not equal to 0, convert to string
                            else entry.setValue(toBeConvertedToDouble);
                        }
                    }

                    if (suspense != 0) lartenqData.put("suspensePremium", df.format(suspense)); //if value is not equal to 0, convert to string
                    else lartenqData.put("suspensePremium", suspense);

                    data = lartenqData;

                }
                else if(data.get("action").equals("FLSURINQ")){
                    Map<String, Object> flsurinqData = (Map<String, Object>) data;
                    for (Map.Entry<String, Object> entry : flsurinqData.entrySet()) {
                        if (this.genericConfig.getFlsurinqMoneyConvertion().stream().anyMatch(o -> o.trim().equals(entry.getKey()))) {
                            String ent = this.convertMoneyWithDecimal(entry.getValue().toString()); //convert value to string
                            entry.setValue(ent);
                        }

                        if(this.genericConfig.getFlsurinqDateConvertion().stream().anyMatch(o -> o.trim().equals(entry.getKey()))) {
                            String ent = this.yyyymmddToMmddyyyy(entry.getValue().toString());
                            entry.setValue(ent);
                        }

                        if(entry.getKey().equals("coverageDetails")) {
                            ArrayList array = (ArrayList)entry.getValue();
                            ArrayList coverageDetailsFinal = new ArrayList();
                            for(int i = 0; i < array.size(); i++) {
                                Map<String, Object> coverage = (Map<String, Object>)array.get(i);
                                if (!coverage.get("hcrtAble").equals("")) {
                                    for (Map.Entry<String, Object> cov : coverage.entrySet()) {
                                        if (this.genericConfig.getFlsurinqMoneyConvertion().stream().anyMatch(o -> o.trim().equals(cov.getKey()))) {
                                            String ent = this.convertMoneyWithDecimal(cov.getValue().toString()); //convert value to string
                                            cov.setValue(ent);
                                        }
                                    }
                                    coverageDetailsFinal.add(coverage);
                                }
                            }
                            data.put("coverageDetails", coverageDetailsFinal);
                        }
                    }
                }
                else if(data.get("action").equals("PRSURINQ")){
                    Map<String, Object> prsurinqData = (Map<String, Object>) data;
                    for (Map.Entry<String, Object> entry : prsurinqData.entrySet()) {
                        if (this.genericConfig.getPrsurinqMoneyConvertion().stream().anyMatch(o -> o.trim().equals(entry.getKey()))) {
                            String ent = this.convertMoneyWithDecimal(entry.getValue().toString()); //convert value to string
                            entry.setValue(ent);
                        }

                        if(this.genericConfig.getPrsurinqDateConvertion().stream().anyMatch(o -> o.trim().equals(entry.getKey()))) {
                            String ent = this.yyyymmddToMmddyyyy(entry.getValue().toString());
                            entry.setValue(ent);
                        }

                        if(entry.getKey().equals("coverageDetails")) {
                            ArrayList array = (ArrayList)entry.getValue();
                            ArrayList coverageDetailsFinal = new ArrayList();
                            for(int i = 0; i < array.size(); i++) {
                                Map<String, Object> coverage = (Map<String, Object>)array.get(i);
                                if (!coverage.get("hcrtAble").equals("")) {
                                    for (Map.Entry<String, Object> cov : coverage.entrySet()) {
                                        if (this.genericConfig.getPrsurinqMoneyConvertion().stream().anyMatch(o -> o.trim().equals(cov.getKey()))) {
                                            String ent = this.convertMoneyWithDecimal(cov.getValue().toString()); //convert value to string
                                            cov.setValue(ent);
                                        }
                                    }
                                    coverageDetailsFinal.add(coverage);
                                }
                            }
                            data.put("coverageDetails", coverageDetailsFinal);
                        }
                    }
                }
                else if(data.get("action").equals("PRSURVAL")){
                    Map<String, Object> prsurvalData = (Map<String, Object>) data;
                    for (Map.Entry<String, Object> entry : prsurvalData.entrySet()) {
                        if (this.genericConfig.getPrsurinqMoneyConvertion().stream().anyMatch(o -> o.trim().equals(entry.getKey()))) {
                            String ent = this.convertMoneyWithDecimal(entry.getValue().toString()); //convert value to string
                            entry.setValue(ent);
                        }

                        if(this.genericConfig.getPrsurinqDateConvertion().stream().anyMatch(o -> o.trim().equals(entry.getKey()))) {
                            String ent = this.yyyymmddToMmddyyyy(entry.getValue().toString());
                            entry.setValue(ent);
                        }

                        if(entry.getKey().equals("coverageDetails")) {
                            ArrayList array = (ArrayList)entry.getValue();
                            ArrayList coverageDetailsFinal = new ArrayList();
                            for(int i = 0; i < array.size(); i++) {
                                Map<String, Object> coverage = (Map<String, Object>)array.get(i);
                                if (!coverage.get("hcrtAble").equals("")) {
                                    for (Map.Entry<String, Object> cov : coverage.entrySet()) {
                                        if (this.genericConfig.getPrsurinqMoneyConvertion().stream().anyMatch(o -> o.trim().equals(cov.getKey()))) {
                                            String ent = this.convertMoneyWithDecimal(cov.getValue().toString()); //convert value to string
                                            cov.setValue(ent);
                                        }
                                    }
                                    coverageDetailsFinal.add(coverage);
                                }
                            }
                            data.put("coverageDetails", coverageDetailsFinal);
                        }
                    }
                }
                else if(data.get("action").equals("CDIVINQ")){
                    Map<String, Object> prsurvalData = (Map<String, Object>) data;
                    for (Map.Entry<String, Object> entry : prsurvalData.entrySet()) {
                        if (this.genericConfig.getMoneyConvertion().stream().anyMatch(o -> o.trim().equals(entry.getKey()))) {
                            String ent = this.convertMoneyWithDecimal(entry.getValue().toString()); //convert value to string
                            entry.setValue(ent);
                        }

                        if(this.genericConfig.getDateConvertion().stream().anyMatch(o -> o.trim().equals(entry.getKey()))) {
                            String ent = this.yyyymmddToMmddyyyy(entry.getValue().toString());
                            entry.setValue(ent);
                        }

                        if(entry.getKey().equals("coverageDetails")) {
                            ArrayList array = (ArrayList)entry.getValue();
                            ArrayList coverageDetailsFinal = new ArrayList();
                            for(int i = 0; i < array.size(); i++) {
                                Map<String, Object> coverage = (Map<String, Object>)array.get(i);
                                if (!coverage.get("hcrtAble").equals("")) {
                                    for (Map.Entry<String, Object> cov : coverage.entrySet()) {
                                        if (this.genericConfig.getMoneyConvertion().stream().anyMatch(o -> o.trim().equals(cov.getKey()))) {
                                            String ent = this.convertMoneyWithDecimal(cov.getValue().toString()); //convert value to string
                                            cov.setValue(ent);
                                        }

                                        if(this.genericConfig.getDateConvertion().stream().anyMatch(o -> o.trim().equals(cov.getKey()))) {
                                            String ent = this.yyyymmddToMmddyyyy(cov.getValue().toString());
                                            cov.setValue(ent);
                                        }
                                    }
                                    coverageDetailsFinal.add(coverage);
                                }
                            }
                            data.put("coverageDetails", coverageDetailsFinal);
                        }
                    }
                }
                else {
                    Map<String, Object> responseData = (Map<String, Object>) data;
                    for (Map.Entry<String, Object> entry : responseData.entrySet()) {
                        if (this.genericConfig.getMoneyConvertion().stream().anyMatch(o -> o.trim().equals(entry.getKey()))) {
                            String ent = this.convertMoneyWithDecimal(entry.getValue().toString()); //convert value to string
                            entry.setValue(ent);
                        }

                        if(this.genericConfig.getDateConvertion().stream().anyMatch(o -> o.trim().equals(entry.getKey()))) {
                            String ent = this.yyyymmddToMmddyyyy(entry.getValue().toString());
                            entry.setValue(ent);
                        }

                    }
                }
            }
        }
        catch(Exception ex){
            System.out.print(ex.getMessage());
        }

        return data;
    }

    public String convertMoneyWithDecimal (String data) {
        DecimalFormat df = new DecimalFormat("#,###.00");
        String convertedString = data;
        Boolean isNegative = false;
        if(convertedString.contains("-")) isNegative = true;
        convertedString = convertedString.replace("+", "").replace("-", ""); //remove sign

        String entWithDecimal = "0";
        entWithDecimal = convertedString.substring(0, convertedString.length() - 2) + "." + convertedString.substring(convertedString.length() - 2, convertedString.length()); //put decimal point before the last two digits
        double toBeConvertedToDouble = Double.parseDouble(entWithDecimal);

        if (toBeConvertedToDouble == 0)  //if value is not equal to 0, convert to string
            return convertedString = "0";
        else {
            if(isNegative) return convertedString = "-" + df.format(toBeConvertedToDouble);
            else return convertedString = df.format(toBeConvertedToDouble);
        }
    }

    public String yyyymmddToMmddyyyy (String value) {
        String returnValue = "";
        try {
            SimpleDateFormat yyyymmdd = new SimpleDateFormat("yyyy/MM/dd");
            SimpleDateFormat mmddyyyy = new SimpleDateFormat("MM/dd/yyyy");
            Boolean isValidDate = true;
            if (value.toString().equals("00000000") || value.toString().equals("99999999") ) isValidDate = false;

            if (isValidDate) {
                String formatDate = this.DateFormatter(value.toString());
                Date date = yyyymmdd.parse(formatDate);
                returnValue = mmddyyyy.format(date);
            }
            else returnValue = "";

        }
        catch (Exception ex) {

        }

        return returnValue;
    }

    public String unformatMoney (Map<String, Object> moneyData) {
        String returnMoney = "";
//        double d = Double.parseDouble(moneyData.get("money").toString());

        if(moneyData.containsKey("length")) returnMoney += this.zeroFiller((int)moneyData.get("length") - 2) + moneyData.get("money").toString() + "00";

        return returnMoney;
    }

    public String zeroFiller(int fillSpaceLength) {

        String zerofill = IntStream.range(0, fillSpaceLength).mapToObj(i -> "0").collect(Collectors.joining(""));
        return zerofill;
    }

}
