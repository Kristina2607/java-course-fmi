/**
 * ============================================================================
 *  LAB 02 · INTERACTIVE SNIPPET
 * ============================================================================
 *
 *    PREDICT every println below.
 *
 */
public class AccountingForPolymorphism {

    static class Account {
        String kind = "generic";

        String describe() {
            return "generic account";
        }

        String report() {
            return kind + " / " + describe();
        }
    }

    static final class Savings extends Account {
        String kind = "savings";

        @Override
        String describe() {
            return "savings account";
        }
    }

    public static void main(String... args) {
        Account acc = new Savings(); //Reference type (compile-time type): Account
                                    //Actual object type (runtime type): Savings -> dynamic method dispatch (runtime polymorphism)

        System.out.println(acc.kind);
        // PREDICT: generic  WHY: Защото достъпът до полета се определя от типа на референцията, а не от реалния тип на обекта.

        System.out.println(acc.describe());
        // PREDICT: savings account   WHY: ____

        System.out.println(acc.report()); //generic / savings account
        //field hiding - обектът Savings реално съдържа две различни полета kind – едното наследено от Account, а другото декларирано в Savings 

        System.out.println("-----");

        Savings s = new Savings();
        System.out.println(s.kind);              // PREDICT: savings
        System.out.println(((Account) s).kind);  // PREDICT: generic
                            //правим upcasting до Account, Но cast не променя реалния обект!
        System.out.println(s.report()); // genric / savings account
                            //Полето се избира според класа, в който е написан кодът на метода (Account). Тоест kind означава Account.kind.
    }                    

    //Методите могат да бъдат polymorphic(чрез override), но полетата (fields) не са!
}
