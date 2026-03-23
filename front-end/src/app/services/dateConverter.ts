export class  DateConverter{

    static toISO(date:Date) : string | null{
        return date ? date.toISOString() : null;
    }
}